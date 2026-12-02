package cc.goonclient.jtokens.strategy;

import cc.goonclient.jtokens.parsers.Parser;

public interface TypeResolutionStrategy {
    /**
     * @param type The strategy string
     * @return The parser for the strategy
     */
    Parser<?> getParser(String type);
}
