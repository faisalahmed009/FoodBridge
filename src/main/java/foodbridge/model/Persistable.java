package foodbridge.model;

/**
 * Interface demonstrating Abstraction and Contract-based design.
 * Any model class implementing Persistable guarantees it can convert its state
 * into a single text line for saving in local files.
 */
public interface Persistable {
    String getId();
    String toStorageString();
}