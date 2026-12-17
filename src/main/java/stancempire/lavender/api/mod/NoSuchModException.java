package stancempire.lavender.api.mod;

public class NoSuchModException extends Exception
{
    public NoSuchModException(String modId)
    {
        String exceptionMessage = "No mod exists with ID '%s' in Mod List!".formatted(
                modId
        );
        super(exceptionMessage);
    }
}
