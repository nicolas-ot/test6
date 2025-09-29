import static java.lang.StringTemplate.STR;

public class Main {
    public static void main(String[] args) {
        String name = "Lokesh";

        //STR
        String message = STR."Greetings \{name}.";

        //FMT
        //String message = STR."Greetings %-12s\{name}.";

        //RAW
        //StringTemplate st = RAW."Greetings \{name}.";
        //String message = STR.process(st);
    }
}
