package uoc.ds.pr.repository.linear;

import edu.uoc.ds.adt.nonlinear.DictionaryAVLImpl;
import uoc.ds.pr.exceptions.ExtensionNotFoundException;
import uoc.ds.pr.model.Extension;

/** Certified extensions in an AVL ordered by identifier (PEC2 design). */
public class ExtensionRepository {

    private final DictionaryAVLImpl<String, Extension> extensions = new DictionaryAVLImpl<>();

    public void addOrUpdateExtension(String extensionId, String name, String developer,
                                     String packagePath, String version) {
        Extension extension = extensions.get(extensionId);
        if (extension == null) {
            extensions.put(extensionId, new Extension(extensionId, name, developer, packagePath, version));
        } else {
            extension.update(name, developer, packagePath, version);
        }
    }

    public Extension getExtension(String extensionId) {
        return extensions.get(extensionId);
    }

    public Extension getExtensionOrThrow(String extensionId) throws ExtensionNotFoundException {
        Extension extension = extensions.get(extensionId);
        if (extension == null) throw new ExtensionNotFoundException();
        return extension;
    }

    public int numExtensions() {
        return extensions.size();
    }
}
