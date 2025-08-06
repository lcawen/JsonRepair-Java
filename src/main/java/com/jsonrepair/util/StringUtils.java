package com.jsonrepair.util;

import java.util.regex.Pattern;

/**
 * Utility class for string operations used in JSON repair
 * 
 * This class provides various utility methods for character classification
 * and string manipulation during JSON repair process.
 */
public class StringUtils {
    
    // Character codes for whitespace detection
    private static final int CODE_SPACE = 0x20; // " "
    private static final int CODE_NEWLINE = 0xa; // "\n"
    private static final int CODE_TAB = 0x9; // "\t"
    private static final int CODE_RETURN = 0xd; // "\r"
    private static final int CODE_NON_BREAKING_SPACE = 0xa0;
    private static final int CODE_EN_QUAD = 0x2000;
    private static final int CODE_HAIR_SPACE = 0x200a;
    private static final int CODE_NARROW_NO_BREAK_SPACE = 0x202f;
    private static final int CODE_MEDIUM_MATHEMATICAL_SPACE = 0x205f;
    private static final int CODE_IDEOGRAPHIC_SPACE = 0x3000;
    
    // Regex patterns
    private static final Pattern URL_START_PATTERN = Pattern.compile("^(http|https|ftp|mailto|file|data|irc)://$");
    private static final Pattern URL_CHAR_PATTERN = Pattern.compile("^[A-Za-z0-9-._~:/?#@!$&'()*+;=]$");
    private static final Pattern START_OF_VALUE_PATTERN = Pattern.compile("^[\\[\\{\\w\\-]$");
    private static final Pattern ENDS_WITH_COMMA_OR_NEWLINE_PATTERN = Pattern.compile("[,\\n][ \\t\\r]*$");
    
    /**
     * Check if a character is a hexadecimal digit
     */
    public static boolean isHex(char ch) {
        return Character.isDigit(ch) || (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F');
    }
    
    /**
     * Check if a character is a digit
     */
    public static boolean isDigit(char ch) {
        return ch >= '0' && ch <= '9';
    }
    
    /**
     * Check if a character is valid in a JSON string
     */
    public static boolean isValidStringCharacter(char ch) {
        return ch >= '\u0020';
    }
    
    /**
     * Check if a character is a delimiter
     */
    public static boolean isDelimiter(char ch) {
        return ",:[]/{}()\n+".indexOf(ch) != -1;
    }
    
    /**
     * Check if a character can be the start of a function name
     */
    public static boolean isFunctionNameCharStart(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_' || ch == '$';
    }
    
    /**
     * Check if a character can be part of a function name
     */
    public static boolean isFunctionNameChar(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || 
               ch == '_' || ch == '$' || (ch >= '0' && ch <= '9');
    }
    
    /**
     * Check if a character is a delimiter for unquoted strings
     */
    public static boolean isUnquotedStringDelimiter(char ch) {
        return ",[]/{}\n+".indexOf(ch) != -1;
    }
    
    /**
     * Check if a character can be the start of a value
     */
    public static boolean isStartOfValue(char ch) {
        return isQuote(ch) || START_OF_VALUE_PATTERN.matcher(String.valueOf(ch)).matches();
    }
    
    /**
     * Check if a character is a control character
     */
    public static boolean isControlCharacter(char ch) {
        return ch == '\n' || ch == '\r' || ch == '\t' || ch == '\b' || ch == '\f';
    }
    
    /**
     * Check if a character is whitespace
     */
    public static boolean isWhitespace(String text, int index) {
        if (index >= text.length()) return false;
        int code = text.charAt(index);
        return code == CODE_SPACE || code == CODE_NEWLINE || code == CODE_TAB || code == CODE_RETURN;
    }
    
    /**
     * Check if a character is whitespace except newline
     */
    public static boolean isWhitespaceExceptNewline(String text, int index) {
        if (index >= text.length()) return false;
        int code = text.charAt(index);
        return code == CODE_SPACE || code == CODE_TAB || code == CODE_RETURN;
    }
    
    /**
     * Check if a character is special whitespace
     */
    public static boolean isSpecialWhitespace(String text, int index) {
        if (index >= text.length()) return false;
        int code = text.charAt(index);
        return code == CODE_NON_BREAKING_SPACE ||
               (code >= CODE_EN_QUAD && code <= CODE_HAIR_SPACE) ||
               code == CODE_NARROW_NO_BREAK_SPACE ||
               code == CODE_MEDIUM_MATHEMATICAL_SPACE ||
               code == CODE_IDEOGRAPHIC_SPACE;
    }
    
    /**
     * Check if a character is a quote
     */
    public static boolean isQuote(char ch) {
        return isDoubleQuoteLike(ch) || isSingleQuoteLike(ch);
    }
    
    /**
     * Check if a character is a double quote or similar
     */
    public static boolean isDoubleQuoteLike(char ch) {
        return ch == '"' || ch == '\u201c' || ch == '\u201d';
    }
    
    /**
     * Check if a character is a double quote
     */
    public static boolean isDoubleQuote(char ch) {
        return ch == '"';
    }
    
    /**
     * Check if a character is a single quote or similar
     */
    public static boolean isSingleQuoteLike(char ch) {
        return ch == '\'' || ch == '\u2018' || ch == '\u2019' || ch == '\u0060' || ch == '\u00b4';
    }
    
    /**
     * Check if a character is a single quote
     */
    public static boolean isSingleQuote(char ch) {
        return ch == '\'';
    }
    
    /**
     * Strip the last occurrence of a string from another string
     */
    public static String stripLastOccurrence(String text, String textToStrip) {
        return stripLastOccurrence(text, textToStrip, false);
    }
    
    /**
     * Strip the last occurrence of a string from another string
     */
    public static String stripLastOccurrence(String text, String textToStrip, boolean stripRemainingText) {
        int index = text.lastIndexOf(textToStrip);
        if (index == -1) {
            return text;
        }
        return text.substring(0, index) + (stripRemainingText ? "" : text.substring(index + 1));
    }
    
    /**
     * Insert text before the last whitespace in a string
     */
    public static String insertBeforeLastWhitespace(String text, String textToInsert) {
        int index = text.length();
        
        if (index == 0 || !isWhitespace(text, index - 1)) {
            return text + textToInsert;
        }
        
        while (index > 0 && isWhitespace(text, index - 1)) {
            index--;
        }
        
        return text.substring(0, index) + textToInsert + text.substring(index);
    }
    
    /**
     * Remove characters at a specific index
     */
    public static String removeAtIndex(String text, int start, int count) {
        return text.substring(0, start) + text.substring(start + count);
    }
    
    /**
     * Check if a string ends with comma or newline
     */
    public static boolean endsWithCommaOrNewline(String text) {
        return ENDS_WITH_COMMA_OR_NEWLINE_PATTERN.matcher(text).find();
    }
    
    /**
     * Check if a string matches URL start pattern
     */
    public static boolean matchesUrlStart(String text) {
        return URL_START_PATTERN.matcher(text).matches();
    }
    
    /**
     * Check if a character matches URL character pattern
     */
    public static boolean matchesUrlChar(char ch) {
        return URL_CHAR_PATTERN.matcher(String.valueOf(ch)).matches();
    }
    
    /**
     * Find the previous non-whitespace index
     */
    public static int prevNonWhitespaceIndex(String text, int start) {
        int prev = start;
        while (prev > 0 && isWhitespace(text, prev)) {
            prev--;
        }
        return prev;
    }
} 