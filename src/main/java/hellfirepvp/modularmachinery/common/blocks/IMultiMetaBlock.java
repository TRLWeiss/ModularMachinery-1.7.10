package hellfirepvp.modularmachinery.common.blocks;

/**
 * Interface for blocks that have multiple metadata variants with different names.
 */
public interface IMultiMetaBlock {
    /**
     * Returns the sub-names for each metadata value.
     * Example: {"input", "output"} for metadata 0 and 1.
     */
    String[] getSubNames();
}
