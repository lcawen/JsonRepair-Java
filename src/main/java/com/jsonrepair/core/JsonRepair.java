package com.jsonrepair.core;

import com.jsonrepair.exception.JsonRepairException;
import com.jsonrepair.util.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Core JSON repair functionality
 * 
 * This class provides the main logic for repairing invalid JSON documents.
 * It can fix various issues like missing quotes, commas, brackets, etc.
 */
public class JsonRepair {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // Control character mappings
    private static final Map<Character, String> CONTROL_CHARACTERS = new HashMap<>();
    static {
        CONTROL_CHARACTERS.put('\b', "\\b");
        CONTROL_CHARACTERS.put('\f', "\\f");
        CONTROL_CHARACTERS.put('\n', "\\n");
        CONTROL_CHARACTERS.put('\r', "\\r");
        CONTROL_CHARACTERS.put('\t', "\\t");
    }
    
    // Escape character mappings
    private static final Map<Character, Character> ESCAPE_CHARACTERS = new HashMap<>();
    static {
        ESCAPE_CHARACTERS.put('"', '"');
        ESCAPE_CHARACTERS.put('\\', '\\');
        ESCAPE_CHARACTERS.put('/', '/');
        ESCAPE_CHARACTERS.put('b', '\b');
        ESCAPE_CHARACTERS.put('f', '\f');
        ESCAPE_CHARACTERS.put('n', '\n');
        ESCAPE_CHARACTERS.put('r', '\r');
        ESCAPE_CHARACTERS.put('t', '\t');
    }
    
    /**
     * Repair a string containing an invalid JSON document.
     * 
     * @param text the invalid JSON text to repair
     * @return the repaired JSON string
     * @throws JsonRepairException if the JSON cannot be repaired
     */
    public static String jsonrepair(String text) {
        if (text == null) {
            throw new JsonRepairException("Input text cannot be null", 0);
        }
        
        JsonRepairParser parser = new JsonRepairParser(text);
        return parser.parse();
    }
    
    /**
     * Validate that the repaired JSON is valid by parsing it
     * 
     * @param json the JSON string to validate
     * @return true if the JSON is valid
     */
    public static boolean isValidJson(String json) {
        try {
            objectMapper.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            System.out.println("Invalid JSON: " + e.getMessage() + e.toString());
            return false;
        }
    }
    
    /**
     * Internal parser class that handles the JSON repair logic
     */
    private static class JsonRepairParser {
        private final String text;
        private int i = 0; // current index in text
        private StringBuilder output = new StringBuilder(); // generated output
        
        public JsonRepairParser(String text) {
            this.text = text;
        }
        
        public String parse() {
            parseMarkdownCodeBlock(new String[]{"```", "[```", "{```"});
            
            boolean processed = parseValue();
            if (!processed) {
                throwUnexpectedEnd();
            }
            
            parseMarkdownCodeBlock(new String[]{"```", "```]", "```}"});
            
            boolean processedComma = parseCharacter(',');
            if (processedComma) {
                parseWhitespaceAndSkipComments();
            }
            
            if (i < text.length() && StringUtils.isStartOfValue(text.charAt(i)) && 
                StringUtils.endsWithCommaOrNewline(output.toString())) {
                // start of a new value after end of the root level object: looks like
                // newline delimited JSON -> turn into a root level array
                if (!processedComma) {
                    // repair missing comma
                    output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), ","));
                }
                
                parseNewlineDelimitedJSON();
            } else if (processedComma) {
                // repair: remove trailing comma
                output = new StringBuilder(StringUtils.stripLastOccurrence(output.toString(), ","));
            }
            
            // repair redundant end quotes
            while (i < text.length() && (text.charAt(i) == '}' || text.charAt(i) == ']')) {
                i++;
                parseWhitespaceAndSkipComments();
            }
            
            if (i >= text.length()) {
                // reached the end of the document properly
                return output.toString();
            }
            
            throwUnexpectedCharacter();
            return null; // unreachable
        }
        
        private boolean parseValue() {
            parseWhitespaceAndSkipComments();
            boolean processed = parseObject() || parseArray() || parseString() || 
                              parseNumber() || parseKeywords() || parseUnquotedString(false) || parseRegex();
            parseWhitespaceAndSkipComments();
            return processed;
        }
        
        private boolean parseWhitespaceAndSkipComments() {
            return parseWhitespaceAndSkipComments(true);
        }
        
        private boolean parseWhitespaceAndSkipComments(boolean skipNewline) {
            int start = i;
            
            boolean changed = parseWhitespace(skipNewline);
            do {
                changed = parseComment();
                if (changed) {
                    changed = parseWhitespace(skipNewline);
                }
            } while (changed);
            
            return i > start;
        }
        
        private boolean parseWhitespace(boolean skipNewline) {
            StringBuilder whitespace = new StringBuilder();
            
            while (i < text.length()) {
                char ch = text.charAt(i);
                boolean isWhitespace = skipNewline ? StringUtils.isWhitespace(text, i) : 
                                                   StringUtils.isWhitespaceExceptNewline(text, i);
                
                // Check if we're about to encounter a comment
                if (i < text.length() - 1 && text.charAt(i) == '/' && 
                    (text.charAt(i + 1) == '*' || text.charAt(i + 1) == '/')) {
                    break;
                }
                
                if (isWhitespace) {
                    whitespace.append(ch);
                    i++;
                } else if (StringUtils.isSpecialWhitespace(text, i)) {
                    // repair special whitespace
                    whitespace.append(' ');
                    i++;
                } else {
                    break;
                }
            }
            
            if (whitespace.length() > 0) {
                output.append(whitespace);
                return true;
            }
            
            return false;
        }
        
        private boolean parseComment() {
            // find a block comment '/* ... */'
            if (i < text.length() - 1 && text.charAt(i) == '/' && text.charAt(i + 1) == '*') {
                // repair block comment by skipping it
                while (i < text.length() && !atEndOfBlockComment(i)) {
                    i++;
                }
                if (i < text.length() - 1) {
                    i += 2;
                }
                // skip any whitespace after the comment
                while (i < text.length() && StringUtils.isWhitespace(text, i)) {
                    i++;
                }
                return true;
            }
            
            // find a line comment '// ...'
            if (i < text.length() - 1 && text.charAt(i) == '/' && text.charAt(i + 1) == '/') {
                // repair line comment by skipping it
                while (i < text.length() && text.charAt(i) != '\n') {
                    i++;
                }
                // also skip the newline character
                if (i < text.length() && text.charAt(i) == '\n') {
                    i++;
                }
                // skip any whitespace after the newline (indentation)
                while (i < text.length() && StringUtils.isWhitespace(text, i)) {
                    i++;
                }
                return true;
            }
            
            return false;
        }
        
        private boolean atEndOfBlockComment(int index) {
            return index < text.length() - 1 && text.charAt(index) == '*' && text.charAt(index + 1) == '/';
        }
        
        private boolean parseMarkdownCodeBlock(String[] blocks) {
            // find and skip over a Markdown fenced code block
            if (skipMarkdownCodeBlock(blocks)) {
                if (i < text.length() && StringUtils.isFunctionNameCharStart(text.charAt(i))) {
                    // strip the optional language specifier like "json"
                    while (i < text.length() && StringUtils.isFunctionNameChar(text.charAt(i))) {
                        i++;
                    }
                }
                
                parseWhitespaceAndSkipComments();
                return true;
            }
            
            return false;
        }
        
        private boolean skipMarkdownCodeBlock(String[] blocks) {
            for (String block : blocks) {
                if (i + block.length() <= text.length() && 
                    text.substring(i, i + block.length()).equals(block)) {
                    i += block.length();
                    return true;
                }
            }
            return false;
        }
        
        private boolean parseCharacter(char ch) {
            if (i < text.length() && text.charAt(i) == ch) {
                output.append(ch);
                i++;
                return true;
            }
            return false;
        }
        
        private boolean skipCharacter(char ch) {
            if (i < text.length() && text.charAt(i) == ch) {
                i++;
                return true;
            }
            return false;
        }
        
        /**
         * Skip ellipsis like "[1,2,3,...]" or "[1,2,3,...,9]" or "[...,7,8,9]"
         */
        private boolean skipEllipsis() {
            parseWhitespaceAndSkipComments();
            
            if (i < text.length() - 2 && text.charAt(i) == '.' && 
                text.charAt(i + 1) == '.' && text.charAt(i + 2) == '.') {
                // repair: remove the ellipsis (three dots) and optionally a comma
                i += 3;
                parseWhitespaceAndSkipComments();
                skipCharacter(',');
                return true;
            }
            
            return false;
        }
        
        /**
         * Parse an object like '{"key": "value"}'
         */
        private boolean parseObject() {
            if (i < text.length() && text.charAt(i) == '{') {
                output.append('{');
                i++;
                parseWhitespaceAndSkipComments();
                
                // repair: skip leading comma like in {, message: "hi"}
                if (skipCharacter(',')) {
                    parseWhitespaceAndSkipComments();
                }
                
                boolean initial = true;
                while (i < text.length() && text.charAt(i) != '}') {
                    boolean processedComma;
                    if (!initial) {
                        processedComma = parseCharacter(',');
                        if (!processedComma) {
                            // repair missing comma
                            output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), ","));
                        }
                        parseWhitespaceAndSkipComments();
                    } else {
                        processedComma = true;
                        initial = false;
                    }
                    
                    skipEllipsis();
                    
                    boolean processedKey = parseString() || parseUnquotedString(true);
                    if (!processedKey) {
                        if (i < text.length() && (text.charAt(i) == '}' || text.charAt(i) == '{' || 
                            text.charAt(i) == ']' || text.charAt(i) == '[')) {
                            // repair trailing comma
                            output = new StringBuilder(StringUtils.stripLastOccurrence(output.toString(), ","));
                        } else {
                            throwObjectKeyExpected();
                        }
                        break;
                    }
                    
                    parseWhitespaceAndSkipComments();
                    boolean processedColon = parseCharacter(':');
                    boolean truncatedText = i >= text.length();
                    if (!processedColon) {
                        if (i < text.length() && StringUtils.isStartOfValue(text.charAt(i)) || truncatedText) {
                            // repair missing colon
                            output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), ":"));
                        } else {
                            throwColonExpected();
                        }
                    }
                    boolean processedValue = parseValue();
                    if (!processedValue) {
                        if (processedColon || truncatedText) {
                            // repair missing object value
                            output.append("null");
                        } else {
                            throwColonExpected();
                        }
                    }
                }
                
                if (i < text.length() && text.charAt(i) == '}') {
                    output.append('}');
                    i++;
                } else {
                    // repair missing end bracket
                    output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), "}"));
                }
                
                return true;
            }
            
            return false;
        }
        
        /**
         * Parse an array like '["item1", "item2", ...]'
         */
        private boolean parseArray() {
            if (i < text.length() && text.charAt(i) == '[') {
                output.append('[');
                i++;
                parseWhitespaceAndSkipComments();
                
                // repair: skip leading comma like in [,1,2,3]
                if (skipCharacter(',')) {
                    parseWhitespaceAndSkipComments();
                }
                
                boolean initial = true;
                while (i < text.length() && text.charAt(i) != ']') {
                    if (!initial) {
                        boolean processedComma = parseCharacter(',');
                        if (!processedComma) {
                            // repair missing comma
                            output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), ","));
                        }
                    } else {
                        initial = false;
                    }
                    
                    skipEllipsis();
                    
                    boolean processedValue = parseValue();
                    if (!processedValue) {
                        // repair trailing comma
                        output = new StringBuilder(StringUtils.stripLastOccurrence(output.toString(), ","));
                        break;
                    }
                }
                
                if (i < text.length() && text.charAt(i) == ']') {
                    output.append(']');
                    i++;
                } else {
                    // repair missing closing array bracket
                    output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), "]"));
                }
                
                return true;
            }
            
            return false;
        }
        
        /**
         * Parse and repair Newline Delimited JSON (NDJSON)
         */
        private void parseNewlineDelimitedJSON() {
            // repair NDJSON
            boolean initial = true;
            boolean processedValue = true;
            while (processedValue) {
                if (!initial) {
                    // parse optional comma, insert when missing
                    boolean processedComma = parseCharacter(',');
                    if (!processedComma) {
                        // repair: add missing comma
                        output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), ","));
                    }
                } else {
                    initial = false;
                }
                
                processedValue = parseValue();
            }
            
            if (!processedValue) {
                // repair: remove trailing comma
                output = new StringBuilder(StringUtils.stripLastOccurrence(output.toString(), ","));
            }
            
            // repair: wrap the output inside array brackets
            output = new StringBuilder("[\n" + output.toString() + "\n]");
        }
        
        /**
         * Parse a string enclosed by double quotes "..."
         */
        private boolean parseString() {
            return parseString(false, -1);
        }

        private boolean parseString(boolean stopAtDelimiter) {
            return parseString(stopAtDelimiter, -1);
        }
        
        private boolean parseString(boolean stopAtDelimiter, int stopAtIndex) {
            boolean skipEscapeChars = i < text.length() && text.charAt(i) == '\\';
            if (skipEscapeChars) {
                // repair: remove the first escape character
                i++;
                skipEscapeChars = true;
            }
            
            if (i < text.length() && StringUtils.isQuote(text.charAt(i))) {
                // determine the end quote type
                Function<Character, Boolean> isEndQuote;
                char startQuote = text.charAt(i);
                if (StringUtils.isDoubleQuote(startQuote)) {
                    isEndQuote = StringUtils::isDoubleQuote;
                } else if (StringUtils.isSingleQuote(startQuote)) {
                    isEndQuote = StringUtils::isSingleQuote;
                } else if (StringUtils.isSingleQuoteLike(startQuote)) {
                    isEndQuote = StringUtils::isSingleQuoteLike;
                } else {
                    isEndQuote = StringUtils::isDoubleQuoteLike;
                }

                int iBefore = i;
                int oBefore = output.length();
                
                StringBuilder str = new StringBuilder("\"");
                i++;
                
                while (true) {
                    if (i >= text.length()) {
                        // end of text, we are missing an end quote
                        int iPrev = StringUtils.prevNonWhitespaceIndex(text, i - 1);
                        if (!stopAtDelimiter && iPrev >= 0 && StringUtils.isDelimiter(text.charAt(iPrev))) {
                            // retry parsing the string, stopping at the first next delimiter
                            i = iBefore;
                            output.setLength(oBefore);
                            return parseString(true);
                        }
                        
                        // repair missing quote
                        str = new StringBuilder(StringUtils.insertBeforeLastWhitespace(str.toString(), "\""));
                        output.append(str);
                        return true;
                    }
                    
                    if (i == stopAtIndex) {
                        // use the stop index detected in the first iteration, and repair end quote
                        str = new StringBuilder(StringUtils.insertBeforeLastWhitespace(str.toString(), "\""));
                        output.append(str);
                        return true;
                    }
                    
                    if (isEndQuote.apply(text.charAt(i))) {
                        // end quote
                        int iQuote = i;
                        int oQuote = str.length();
                        str.append('"');
                        i++;
                        output.append(str);
                        
                        parseWhitespaceAndSkipComments(false);
                        
                        if (stopAtDelimiter || i >= text.length() || 
                            (i < text.length() && StringUtils.isDelimiter(text.charAt(i))) ||
                            (i < text.length() && StringUtils.isQuote(text.charAt(i))) ||
                            (i < text.length() && StringUtils.isDigit(text.charAt(i)))) {
                            // The quote is followed by the end of the text, a delimiter,
                            // or a next value. So the quote is indeed the end of the string.
                            parseConcatenatedString();
                            return true;
                        }
                        
                        int iPrevChar = StringUtils.prevNonWhitespaceIndex(text, iQuote - 1);
                        if (iPrevChar >= 0) {
                            char prevChar = text.charAt(iPrevChar);
                            
                            if (prevChar == ',') {
                                // A comma followed by a quote, like '{"a":"b,c,"d":"e"}'.
                                // We assume that the quote is a start quote, and that the end quote
                                // should have been located right before the comma but is missing.
                                i = iBefore;
                                output.setLength(oBefore);
                                return parseString(false, iPrevChar);
                            }
                            
                            if (StringUtils.isDelimiter(prevChar)) {
                                // This is not the right end quote: it is preceded by a delimiter,
                                // and NOT followed by a delimiter. So, there is an end quote missing
                                // parse the string again and then stop at the first next delimiter
                                i = iBefore;
                                output.setLength(oBefore);
                                return parseString(true);
                            }
                        }
                        
                        // revert to right after the quote but before any whitespace, and continue parsing the string
                        output.setLength(oBefore);
                        i = iQuote + 1;
                        
                        // repair unescaped quote
                        str = new StringBuilder(str.substring(0, oQuote) + "\\" + str.substring(oQuote));
                    } else if (stopAtDelimiter && i < text.length() && 
                               StringUtils.isUnquotedStringDelimiter(text.charAt(i))) {
                        // we're in the mode to stop the string at the first delimiter
                        // because there is an end quote missing
                        
                        // test start of an url like "https://..." (this would be parsed as a comment)
                        if (i > 0 && text.charAt(i - 1) == ':' && 
                            i + 1 < text.length() && 
                            StringUtils.matchesUrlStart(text.substring(iBefore + 1, i + 2))) {
                            while (i < text.length() && StringUtils.matchesUrlChar(text.charAt(i))) {
                                str.append(text.charAt(i));
                                i++;
                            }
                        }
                        
                        // repair missing quote
                        str = new StringBuilder(StringUtils.insertBeforeLastWhitespace(str.toString(), "\""));
                        output.append(str);
                        
                        parseConcatenatedString();
                        return true;
                    } else if (i < text.length() && text.charAt(i) == '\\') {
                        // handle escaped content like \n or \u2605
                        if (i + 1 < text.length()) {
                            char charAfter = text.charAt(i + 1);
                            Character escapeChar = ESCAPE_CHARACTERS.get(charAfter);
                            if (escapeChar != null) {
                                str.append(text.substring(i, i + 2));
                                i += 2;
                            } else if (charAfter == 'u') {
                                int j = 2;
                                while (j < 6 && i + j < text.length() && StringUtils.isHex(text.charAt(i + j))) {
                                    j++;
                                }
                                
                                if (j == 6) {
                                    str.append(text.substring(i, i + 6));
                                    i += 6;
                                } else if (i + j >= text.length()) {
                                    // repair invalid or truncated unicode char at the end of the text
                                    // by removing the unicode char and ending the string here
                                    i = text.length();
                                } else {
                                    throwInvalidUnicodeCharacter();
                                }
                            } else {
                                // repair invalid escape character: remove it
                                str.append(charAfter);
                                i += 2;
                            }
                        } else {
                            i++;
                        }
                    } else {
                        // handle regular characters
                        if (i < text.length()) {
                            char ch = text.charAt(i);
                            
                            if (ch == '"' && (i == 0 || text.charAt(i - 1) != '\\')) {
                                // repair unescaped double quote
                                str.append("\\").append(ch);
                                i++;
                            } else if (StringUtils.isControlCharacter(ch)) {
                                // unescaped control character
                                String controlChar = CONTROL_CHARACTERS.get(ch);
                                if (controlChar != null) {
                                    str.append(controlChar);
                                } else {
                                    str.append(ch);
                                }
                                i++;
                            } else {
                                if (!StringUtils.isValidStringCharacter(ch)) {
                                    throwInvalidCharacter(ch);
                                }
                                str.append(ch);
                                i++;
                            }
                        }
                    }
                    
                    if (skipEscapeChars) {
                        // repair: skipped escape character (nothing to do)
                        skipEscapeCharacter();
                    }
                }
            }
            
            return false;
        }
        
        private boolean skipEscapeCharacter() {
            return skipCharacter('\\');
        }
        
        /**
         * Repair concatenated strings like "hello" + "world", change this into "helloworld"
         */
        private boolean parseConcatenatedString() {
            boolean processed = false;
            
            parseWhitespaceAndSkipComments();
            while (i < text.length() && text.charAt(i) == '+') {
                processed = true;
                i++;
                parseWhitespaceAndSkipComments();
                
                // repair: remove the end quote of the first string
                output = new StringBuilder(StringUtils.stripLastOccurrence(output.toString(), "\"", true));
                int start = output.length();
                boolean parsedStr = parseString();
                if (parsedStr) {
                    // repair: remove the start quote of the second string
                    output = new StringBuilder(StringUtils.removeAtIndex(output.toString(), start, 1));
                } else {
                    // repair: remove the + because it is not followed by a string
                    output = new StringBuilder(StringUtils.insertBeforeLastWhitespace(output.toString(), "\""));
                }
            }
            
            return processed;
        }
        
        /**
         * Parse a number like 2.4 or 2.4e6
         */
        private boolean parseNumber() {
            int start = i;
            if (i < text.length() && text.charAt(i) == '-') {
                i++;
                if (atEndOfNumber()) {
                    repairNumberEndingWithNumericSymbol(start);
                    return true;
                }
                if (i >= text.length() || !StringUtils.isDigit(text.charAt(i))) {
                    i = start;
                    return false;
                }
            }
            
            // Note that in JSON leading zeros like "00789" are not allowed.
            // We will allow all leading zeros here though and at the end of parseNumber
            // check against trailing zeros and repair that if needed.
            while (i < text.length() && StringUtils.isDigit(text.charAt(i))) {
                i++;
            }
            
            if (i < text.length() && text.charAt(i) == '.') {
                i++;
                if (atEndOfNumber()) {
                    repairNumberEndingWithNumericSymbol(start);
                    return true;
                }
                if (i >= text.length() || !StringUtils.isDigit(text.charAt(i))) {
                    i = start;
                    return false;
                }
                while (i < text.length() && StringUtils.isDigit(text.charAt(i))) {
                    i++;
                }
            }
            
            if (i < text.length() && (text.charAt(i) == 'e' || text.charAt(i) == 'E')) {
                i++;
                if (i < text.length() && (text.charAt(i) == '-' || text.charAt(i) == '+')) {
                    i++;
                }
                if (atEndOfNumber()) {
                    repairNumberEndingWithNumericSymbol(start);
                    return true;
                }
                if (i >= text.length() || !StringUtils.isDigit(text.charAt(i))) {
                    i = start;
                    return false;
                }
                while (i < text.length() && StringUtils.isDigit(text.charAt(i))) {
                    i++;
                }
            }
            
            // if we're not at the end of the number by this point, allow this to be parsed as another type
            if (!atEndOfNumber()) {
                i = start;
                return false;
            }
            
            if (i > start) {
                // repair a number with leading zeros like "00789"
                String num = text.substring(start, i);
                boolean hasInvalidLeadingZero = num.matches("^0\\d.*");
                
                output.append(hasInvalidLeadingZero ? "\"" + num + "\"" : num);
                return true;
            }
            
            return false;
        }
        
        private boolean atEndOfNumber() {
            return i >= text.length() || 
                   (i < text.length() && StringUtils.isDelimiter(text.charAt(i))) ||
                   (i < text.length() && StringUtils.isWhitespace(text, i));
        }
        
        private void repairNumberEndingWithNumericSymbol(int start) {
            // repair numbers cut off at the end
            // this will only be called when we end after a '.', '-', or 'e' and does not
            // change the number more than it needs to make it valid JSON
            output.append(text.substring(start, i)).append("0");
        }
        
        /**
         * Parse keywords true, false, null
         * Repair Python keywords True, False, None
         */
        private boolean parseKeywords() {
            return parseKeyword("true", "true") || parseKeyword("false", "false") || 
                   parseKeyword("null", "null") || parseKeyword("True", "true") || 
                   parseKeyword("False", "false") || parseKeyword("None", "null");
        }
        
        private boolean parseKeyword(String name, String value) {
            if (i + name.length() <= text.length() && text.substring(i, i + name.length()).equals(name)) {
                output.append(value);
                i += name.length();
                return true;
            }
            return false;
        }
        
        /**
         * Repair an unquoted string by adding quotes around it
         * Repair a MongoDB function call like NumberLong("2")
         * Repair a JSONP function call like callback({...});
         */
        private boolean parseUnquotedString(boolean isKey) {
            // note that the symbol can end with whitespaces: we stop at the next delimiter
            // also, note that we allow strings to contain a slash / in order to support repairing regular expressions
            int start = i;
            
            if (i < text.length() && StringUtils.isFunctionNameCharStart(text.charAt(i))) {
                while (i < text.length() && StringUtils.isFunctionNameChar(text.charAt(i))) {
                    i++;
                }
                
                int j = i;
                while (j < text.length() && StringUtils.isWhitespace(text, j)) {
                    j++;
                }
                
                if (j < text.length() && text.charAt(j) == '(') {
                    // repair a MongoDB function call like NumberLong("2")
                    // repair a JSONP function call like callback({...});
                    i = j + 1;
                    
                    parseValue();
                    
                    if (i < text.length() && text.charAt(i) == ')') {
                        // repair: skip close bracket of function call
                        i++;
                        if (i < text.length() && text.charAt(i) == ';') {
                            // repair: skip semicolon after JSONP call
                            i++;
                        }
                    }
                    
                    return true;
                }
            }
            
            while (i < text.length() && !StringUtils.isUnquotedStringDelimiter(text.charAt(i)) &&
                   !StringUtils.isQuote(text.charAt(i)) && (!isKey || text.charAt(i) != ':')) {
                i++;
            }
            
            // test start of an url like "https://..." (this would be parsed as a comment)
            if (i > 0 && text.charAt(i - 1) == ':' && i + 1 < text.length() &&
                StringUtils.matchesUrlStart(text.substring(start, i + 2))) {
                while (i < text.length() && StringUtils.matchesUrlChar(text.charAt(i))) {
                    i++;
                }
            }
            
            if (i > start) {
                // repair unquoted string
                // also, repair undefined into null
                
                // first, go back to prevent getting trailing whitespaces in the string
                while (i > 0 && StringUtils.isWhitespace(text, i - 1)) {
                    i--;
                }
                
                String symbol = text.substring(start, i);
                output.append(symbol.equals("undefined") ? "null" : "\"" + symbol + "\"");
                
                if (i < text.length() && text.charAt(i) == '"') {
                    // we had a missing start quote, but now we encountered the end quote, so we can skip that one
                    i++;
                }
                
                return true;
            }
            
            return false;
        }
        
        private boolean parseRegex() {
            if (i < text.length() && text.charAt(i) == '/') {
                int start = i;
                i++;
                
                while (i < text.length() && (text.charAt(i) != '/' || 
                       (i > 0 && text.charAt(i - 1) == '\\'))) {
                    i++;
                }
                if (i < text.length()) {
                    i++;
                }
                
                output.append("\"").append(text.substring(start, i)).append("\"");
                return true;
            }
            return false;
        }
        
        // Exception throwing methods
        private void throwInvalidCharacter(char ch) {
            throw new JsonRepairException("Invalid character " + Character.toString(ch), i);
        }
        
        private void throwUnexpectedCharacter() {
            throw new JsonRepairException("Unexpected character " + 
                (i < text.length() ? Character.toString(text.charAt(i)) : "end of string"), i);
        }
        
        private void throwUnexpectedEnd() {
            throw new JsonRepairException("Unexpected end of json string", text.length());
        }
        
        private void throwObjectKeyExpected() {
            throw new JsonRepairException("Object key expected", i);
        }
        
        private void throwColonExpected() {
            throw new JsonRepairException("Colon expected", i);
        }
        
        private void throwInvalidUnicodeCharacter() {
            String chars = i + 6 <= text.length() ? text.substring(i, i + 6) : text.substring(i);
            throw new JsonRepairException("Invalid unicode character \"" + chars + "\"", i);
        }
    }
    
    @FunctionalInterface
    private interface QuoteChecker {
        boolean apply(char ch);
    }
} 