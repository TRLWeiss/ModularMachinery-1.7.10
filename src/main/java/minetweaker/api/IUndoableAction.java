package minetweaker.api;

public interface IUndoableAction extends IAction {
    boolean canUndo();
    void undo();
    String describeUndo();
}
