package domain;

public interface Validator<T extends Entity> {

    void validate(T entity) throws ValidationException;
}