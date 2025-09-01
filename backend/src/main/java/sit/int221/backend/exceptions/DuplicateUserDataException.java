package sit.int221.backend.exceptions;

import java.util.List;
import java.util.ArrayList;

public class DuplicateUserDataException extends RuntimeException {
    private List<String> duplicateFields;
    
    public DuplicateUserDataException(String message) {
        super(message);
        this.duplicateFields = new ArrayList<>();
    }
    
    public DuplicateUserDataException(String message, List<String> duplicateFields) {
        super(message);
        this.duplicateFields = duplicateFields;
    }
    
    public List<String> getDuplicateFields() {
        return duplicateFields;
    }
    
    public void addDuplicateField(String field) {
        if (this.duplicateFields == null) {
            this.duplicateFields = new ArrayList<>();
        }
        this.duplicateFields.add(field);
    }
}
