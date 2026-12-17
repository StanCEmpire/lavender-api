package stancempire.lavender.api.mod;

public class ModAlreadyExistsException extends Exception
{
    public ModAlreadyExistsException(String modId)
    {
        String exceptionMessage = "Mod '%s' already exits in Mod List!".formatted(
            modId
        );
        super(exceptionMessage);
    }
}
