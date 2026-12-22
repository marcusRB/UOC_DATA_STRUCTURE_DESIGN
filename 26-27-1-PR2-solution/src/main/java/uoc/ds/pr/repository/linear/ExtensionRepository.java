package uoc.ds.pr.repository.linear;

import uoc.ds.pr.exceptions.ExtensionNotFoundException;
import uoc.ds.pr.model.Extension;
import uoc.ds.pr.util.DSLinkedList;

public class ExtensionRepository extends AbstractRepository<Extension> {

    public ExtensionRepository() {
        super(new DSLinkedList<>());
    }

    public Extension addOrUpdateExtension(String extensionId, String name, String packagePath, String version) {
        return addElement(extensionId,
                key -> new Extension(key, name, packagePath, version),
                (extension, data) -> extension.update(name, packagePath, version)
        );
    }

    public Extension getExtension(String extensionId) {
        return getElement(extensionId);
    }

    public Extension getExtensionOrThrow(String extensionId) throws ExtensionNotFoundException {
        return getElementOrThrow(extensionId, ExtensionNotFoundException::new);
    }

    public int numExtensions() {
        return numElements();
    }
}