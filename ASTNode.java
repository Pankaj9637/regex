import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

abstract class ASTNode {
}

class CharNode extends ASTNode {
    private final String character;

    public CharNode(String character) {
        this.character = character;
    }

    public String getChar() {
        return character;
    }

    @Override
    public String toString() {
        return "Char('" + character + "')";
    }
}

class DotNode extends ASTNode {

    @Override
    public String toString() {
        return "Dot(.)";
    }
}

class CharClassNode extends ASTNode {
    private final Set<String> chars;
    private final boolean negated;

    public CharClassNode(Set<String> chars) {
        this(chars, false);
    }

    public CharClassNode(Set<String> chars, boolean negated) {
        this.chars = chars;
        this.negated = negated;
    }

    public Set<String> getChars() {
        return chars;
    }

    public boolean isNegated() {
        return negated;
    }

    @Override
    public String toString() {
        String prefix = negated ? "^" : "";

        List<String> sortedChars = new ArrayList<>(chars);
        sortedChars.sort(String::compareTo);

        StringBuilder charsStr = new StringBuilder();

        int limit = Math.min(10, sortedChars.size());
        for (int i = 0; i < limit; i++) {
            charsStr.append(sortedChars.get(i));
        }

        if (chars.size() > 10) {
            charsStr.append("...");
        }

        return "CharClass([" + prefix + charsStr + "])";
    }
}

class PredefinedClassNode extends ASTNode {
    // 'd', 'D', 'w', 'W', 's', 'S'
    private final String classType;

    public PredefinedClassNode(String classType) {
        this.classType = classType;
    }

    public String getClassType() {
        return classType;
    }

    @Override
    public String toString() {
        return "PredefinedClass(\\" + classType + ")";
    }
}

class QuantifierNode extends ASTNode {
    private final ASTNode child;
    private final int minCount;
    private final Integer maxCount; // null means unlimited
    private final boolean greedy;

    public QuantifierNode(
            ASTNode child,
            int minCount,
            Integer maxCount
    ) {
        this(child, minCount, maxCount, true);
    }

    public QuantifierNode(
            ASTNode child,
            int minCount,
            Integer maxCount,
            boolean greedy
    ) {
        this.child = child;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.greedy = greedy;
    }

    public ASTNode getChild() {
        return child;
    }

    public int getMinCount() {
        return minCount;
    }

    public Integer getMaxCount() {
        return maxCount;
    }

    public boolean isGreedy() {
        return greedy;
    }

    @Override
    public String toString() {
        String q;

        if (minCount == 0 && maxCount != null && maxCount == 1) {
            q = greedy ? "?" : "??";
        } else if (minCount == 0 && maxCount == null) {
            q = greedy ? "*" : "*?";
        } else if (minCount == 1 && maxCount == null) {
            q = greedy ? "+" : "+?";
        } else {
            String max = maxCount == null ? "null" : maxCount.toString();
            q = "{" + minCount + "," + max + "}";

            if (!greedy) {
                q += "?";
            }
        }

        return "Quantifier(" + child + " " + q + ")";
    }
}

class ConcatNode extends ASTNode {
    private final List<ASTNode> children;

    public ConcatNode(List<ASTNode> children) {
        this.children = children;
    }

    public List<ASTNode> getChildren() {
        return children;
    }

    @Override
    public String toString() {
        return "Concat(" + children + ")";
    }
}

class AlternationNode extends ASTNode {
    private final List<ASTNode> alternatives;

    public AlternationNode(List<ASTNode> alternatives) {
        this.alternatives = alternatives;
    }

    public List<ASTNode> getAlternatives() {
        return alternatives;
    }

    @Override
    public String toString() {
        return "Alternation(" + alternatives + ")";
    }
}

class GroupNode extends ASTNode {
    private final ASTNode child;
    private final int groupNumber;

    public GroupNode(ASTNode child, int groupNumber) {
        this.child = child;
        this.groupNumber = groupNumber;
    }

    public ASTNode getChild() {
        return child;
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    @Override
    public String toString() {
        return "Group#" + groupNumber + "(" + child + ")";
    }
}

class NonCapturingGroupNode extends ASTNode {
    private final ASTNode child;

    public NonCapturingGroupNode(ASTNode child) {
        this.child = child;
    }

    public ASTNode getChild() {
        return child;
    }

    @Override
    public String toString() {
        return "NonCapturingGroup(" + child + ")";
    }
}

class BackreferenceNode extends ASTNode {
    private final int groupNumber;

    public BackreferenceNode(int groupNumber) {
        this.groupNumber = groupNumber;
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    @Override
    public String toString() {
        return "Backref(\\" + groupNumber + ")";
    }
}

class AnchorNode extends ASTNode {
    // '^', '$', 'b', 'B'
    private final String anchorType;

    public AnchorNode(String anchorType) {
        this.anchorType = anchorType;
    }

    public String getAnchorType() {
        return anchorType;
    }

    @Override
    public String toString() {
        String symbol = switch (anchorType) {
            case "^" -> "^";
            case "$" -> "$";
            case "b" -> "\\b";
            case "B" -> "\\B";
            default -> anchorType;
        };

        return "Anchor(" + symbol + ")";
    }
}

class LookaheadNode extends ASTNode {
    private final ASTNode child;
    private final boolean positive;

    public LookaheadNode(ASTNode child) {
        this(child, true);
    }

    public LookaheadNode(ASTNode child, boolean positive) {
        this.child = child;
        this.positive = positive;
    }

    public ASTNode getChild() {
        return child;
    }

    public boolean isPositive() {
        return positive;
    }

    @Override
    public String toString() {
        String prefix = positive ? "?=" : "?!";
        return "Lookahead(" + prefix + child + ")";
    }
}

class LookbehindNode extends ASTNode {
    private final ASTNode child;
    private final boolean positive;

    public LookbehindNode(ASTNode child) {
        this(child, true);
    }

    public LookbehindNode(ASTNode child, boolean positive) {
        this.child = child;
        this.positive = positive;
    }

    public ASTNode getChild() {
        return child;
    }

    public boolean isPositive() {
        return positive;
    }

    @Override
    public String toString() {
        String prefix = positive ? "?<=" : "?<!";
        return "Lookbehind(" + prefix + child + ")";
    }
}