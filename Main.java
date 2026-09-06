import java.util.Optional;
import java.util.ArrayList;
/**
 * All possible token types in our regex language
 */
enum TokenType {
    
    CHAR, // Regular character (A-Z, a-z, 0-9, etc.)

    STAR, // * (Zero or more) -> for example: ab*c matches "ac", "abc", "abbc", "abbbbc", etc.
    PLUS, // + (One or more) -> for example: ab+c matches "abc" and "abbc", but not "ac".
    QUESTION, // ? (Zero or one) -> for example: colou?r matches both "color" and "colour".

    // Range quantifiers - generally used together
    // For example,
    // {n}: Matches the preceding token exactly n times.
    // {n,}: Matches the preceding token n or more times.
    // {n,m}: Matches the preceding token at least n times but no more than m times
    LBRACE,
    RBRACE,
    COMMA,

    // http|https matches "http" or "https"
    PIPE,

    // Grouping
    // Generally has 2 purposes:
    // 1. Quantifier - (ha)+ matches "ha", "haha", "hahaha". Without parens, ha+ would match "ha", "haa", "haaa".
    // 2. Capture Grouping - to capture the matched text. For example, if we have regex like (\d{3})-(\d{4}) used on "555-1212", it captures "555" as group 1 and "1212" as group 2.
    LPAREN, // (
    RPAREN, // )

    // Character classes
    // Matches any single character that is present inside the brackets.
    // Example: gr[ae]y matches both "gray" and "grey". [0-9] matches any single digit.
    LBRACKET, // [
    RBRACKET, // ]

    // When used as the first character inside a character class ([...]), it negates the set. It matches any single character not in the set.
    // Example: [^aeiou] matches any single character that is not a lowercase vowel (e.g., "b", "c", "1", "$").
    CARET, // ^
    // When used inside a character class ([...]) between two characters, it defines a range.
    // Example: [a-z] matches any lowercase letter. [a-zA-Z0-9] matches any alphanumeric character.
    DASH, // -

    // Special characters
    // The "wildcard." It matches any single character except (usually) a newline character (\n).
    // Example: h.t matches "hat", "hot", "h8t", "h&t", etc.
    DOT, // .
    // An anchor. It asserts that the current position is the end of the string (or the end of a line in multiline mode).
    // Example: world$ matches "hello world" but does not match "world peace".
    DOLLAR, // $
    // The escape character. It has two main jobs:
    // It removes the special meaning from a metacharacter.
    // It signals the start of a special sequence (like \d).
    // Example (Escape): To match a literal dot, you use \.. To match a literal plus sign, you use \+.
    // Example (Sequence): \d matches a digit.
    BACKSLASH, // \ (for escape sequences)

    // Special escape sequences
    DIGIT, // \d - Matches any digit. Equivalent to [0-9].
    NON_DIGIT, // \D - Matches any non-digit. Equivalent to [^0-9].
    WORD, // \w - Matches any word character (alphanumeric plus underscore). Equivalent to [a-zA-Z0-9_].
    NON_WORD, // \W - Matches any non-word character. Equivalent to [^a-zA-Z0-9_].
    WHITESPACE, // \s - Matches any whitespace character (space, tab, newline, etc.). Equivalent to [ \t\n\r\f\v].
    NON_WHITESPACE, // \S - Matches any non-whitespace character. Equivalent to [^ \t\n\r\f\v].

    // Word boundary - Matches the position between a word character (\w) and a non-word character (\W), or the start/end of the string.
    // Example: \bcat\b matches "cat" in "The cat sat" but does not match "cat" in "tomcat".
    WORD_BOUNDARY, // \b
    NON_WORD_BOUNDARY, // \B

    // Backreferences
    // Matches the exact text that was previously captured by a capturing group ((...)). \1 refers to the first group, \2 to the second, etc.
    // Example: (\w)\1 matches any repeated character, like "oo" in "look" or "ll" in "hello".
    BACKREF, // \1, \2, etc.

    // Lookahead/Lookbehind markers
    LOOKAHEAD_POS, // (?= -> Password(?=.*[0-9]) checks if the password contains at least one digit. Example: "Password123" matches, "Password abc" does not but "Password abc 123" does. Asserts that the pattern inside (?=...) must follow the current position, but isn't part of the match.
    LOOKAHEAD_NEG, // (?! -> Password(?!.*[0-9]) checks if the password does not contain any digits. Example: "Password" matches, "Password123" and "Password abc 123" do not match. Asserts that the pattern inside (?!...) must NOT follow the current position, but isn't part of the match.
    LOOKBEHIND_POS, // (?<= -> (?<=abc) checks if the string contains "abc" before the current position. Example: "abcxyz" matches, "xyzabc" does not. Asserts that the pattern inside (?<=...) must precede the current position, but isn't part of the match.
    LOOKBEHIND_NEG, // (?<! -> (?<!abc) checks if the string does not contain "abc" before the current position. Example: "abcxyz" does not match, "xyzabc" matches. Asserts that the pattern inside (?<!...) must NOT precede the current position, but isn't part of the match.
    NON_CAPTURING, // (?: -> (?:http|https):// groups "http" and "https" for the | operator, but you can't reference it with \1. Doesnt capture anything.

    EOF;
}



record Token(TokenType type , Optional<String> value , int position ){

}




/**
 * lexer
 */
class Lexer {
    String pattern;
    int pos;
    int length;


    Lexer(String pattern ){
        this.pattern = pattern;
        this.pos = 0 ;
        this.length = pattern.length();
    }


    Optional<Character> currentChar(){
        if(this.pos < this.length){
            char c = this.pattern.charAt(this.pos);
            return Optional.of(c);
        }else {
            return Optional.empty();
        }
    }


    Optional<Character> advance(){
       Optional<Character> chr = this.currentChar();
       this.pos +=1;
       return chr;
    }

    private Token handleEscape(){
        int startPos = this.pos;
        this.advance();
        Optional<Character> nextChar = this.currentChar();

        if (nextChar.isEmpty()){
            throw new IllegalArgumentException("Pattern cannot end with backslash at position :"+startPos);

        }
        if (nextChar.isPresent() && nextChar.get() == 'd'){
            this.advance();
            return new Token(TokenType.DIGIT, Optional.of("/d"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'D'){
            this.advance();
            return new Token(TokenType.NON_DIGIT, Optional.of("/D"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'w'){
            this.advance();
            return new Token(TokenType.WORD, Optional.of("/w"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'W'){
            this.advance();
            return new Token(TokenType.NON_WORD, Optional.of("/W"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 's'){
            this.advance();
            return new Token(TokenType.WHITESPACE, Optional.of("/s"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'b'){
            this.advance();
            return new Token(TokenType.WORD_BOUNDARY, Optional.of("/b"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'B'){
            this.advance();
            return new Token(TokenType.NON_WORD_BOUNDARY, Optional.of("/B"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'n'){
            this.advance();
            return new Token(TokenType.CHAR, Optional.of("/n"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 'r'){
            this.advance();
            return new Token(TokenType.CHAR, Optional.of("/r"), startPos);

        }else if (nextChar.isPresent() && nextChar.get() == 't'){
            this.advance();
            return new Token(TokenType.CHAR, Optional.of("/t"), startPos);

        }else{
            this.advance();
            return new Token(TokenType.CHAR, Optional.of(nextChar.get().toString()), startPos);
        }


    }
    private Token handleGroupStart(){
        int startPos = this.pos;
        this.advance();
        if (this.currentChar().isPresent() && this.currentChar().get() == '?'){
            this.advance();
            Optional<Character> nextChar = this.currentChar();

            if(nextChar.isPresent() && nextChar.get() == ':'){
                this.advance();
                return new Token(TokenType.NON_CAPTURING, Optional.of("(?:"), startPos);
            }else if(nextChar.isPresent() && nextChar.get() == '='){
                this.advance();
                return new Token(TokenType.LOOKAHEAD_POS,Optional.of("(?="), startPos);
            }else if(nextChar.isPresent() && nextChar.get() == '!'){
                this.advance();
             return new Token(TokenType.LOOKAHEAD_NEG,Optional.of("(?!"), startPos);
            }else if(nextChar.isPresent() && nextChar.get() == '<'){
                this.advance();
                if (this.currentChar().isPresent() && this.currentChar().get() == '='){
                    this.advance();
                    return new Token(TokenType.LOOKBEHIND_POS,Optional.of("(?<="), startPos);
                }else if(nextChar.isPresent() && nextChar.get() == '='){
                    this.advance();
                return new Token(TokenType.LOOKBEHIND_NEG,Optional.of("(?<!"), startPos);
            }else {
                throw new IllegalArgumentException("Invalid group syntax"+startPos); 
            }
                
            }else {
                throw new IllegalArgumentException("Invalid group syntax"+startPos);

            }
            
        }
        return new Token(TokenType.LPAREN, Optional.of("("), startPos);
       
    }

    ArrayList<Token> tokenize(){
        ArrayList<Token> tokens = new ArrayList<>() ;
        

        while (this.pos < this.length) {
            int startPos = this.pos;
            Optional<Character> chr = this.currentChar();
            if(chr.isPresent() && chr.get()=='\\'){
                Token token = this.handleEscape();
                tokens.add(token);
            }else if(chr.isPresent() && chr.get()=='*') {
                this.advance();
                tokens.add(new Token(TokenType.STAR, Optional.of("*"), startPos));
            }else if(chr.isPresent() && chr.get()=='+') {
                this.advance();
                tokens.add(new Token(TokenType.PLUS, Optional.of("+"), startPos));
            }else if(chr.isPresent() && chr.get()=='?') {
                this.advance();
                tokens.add(new Token(TokenType.QUESTION, Optional.of("?"), startPos));
            }else if(chr.isPresent() && chr.get()=='|') {
                this.advance();
                tokens.add(new Token(TokenType.PIPE, Optional.of("|"), startPos));
            }else if(chr.isPresent() && chr.get()=='[') {
                this.advance();
                tokens.add(new Token(TokenType.LBRACKET, Optional.of("["), startPos));
            }else if(chr.isPresent() && chr.get()==']') {
                this.advance();
                tokens.add(new Token(TokenType.RBRACKET, Optional.of("]"), startPos));
            }else if(chr.isPresent() && chr.get()=='^') {
                this.advance();
                tokens.add(new Token(TokenType.CARET, Optional.of("^"), startPos));
            }else if(chr.isPresent() && chr.get()=='-') {
                this.advance();
                tokens.add(new Token(TokenType.DASH, Optional.of("-"), startPos));
            }else if(chr.isPresent() && chr.get()=='.') {
                this.advance();
                tokens.add(new Token(TokenType.DOT, Optional.of("."), startPos));
            }else if(chr.isPresent() && chr.get()=='$') {
                this.advance();
                tokens.add(new Token(TokenType.DOLLAR, Optional.of("$"), startPos));
            }else if(chr.isPresent() && chr.get()=='(') {
                Token token = this.handleGroupStart() ;
                tokens.add(token);
            }else if(chr.isPresent() && chr.get()==')') {
                this.advance();
                tokens.add(new Token(TokenType.RPAREN, Optional.of(")"), startPos));
            }else if(chr.isPresent() && chr.get()=='{') {
                this.advance();
                tokens.add(new Token(TokenType.LBRACE, Optional.of("{"), startPos));
            }else if(chr.isPresent() && chr.get()=='}') {
                this.advance();
                tokens.add(new Token(TokenType.RBRACE, Optional.of("}"), startPos));
            }else{
                this.advance();
                tokens.add(new Token(TokenType.CHAR, Optional.of(chr.get().toString()), startPos));
            }
        }
        tokens.add(new Token(TokenType.EOF, Optional.empty(), this.pos)) ;
        return tokens;   
    }

}


public class Main {

    public static void main(String[] args) {
        Lexer a = new Lexer("a\\d{1}(?:foo|bar)?");
        ArrayList<Token> b = a.tokenize();
        System.out.println(b);
        
    }
}