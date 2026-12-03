public class ChooseReader {
     public static CarReader forFile(String fileName, Logger logger) {
        if (fileName.endsWith(".txt")){
             return new LinesCarReader(fileName, logger);
        }


        if (fileName.endsWith(".json")) {
            return new JsonCarReader(fileName, logger);}


        throw new IllegalArgumentException("Unsupported file type: " + fileName);
    }
}
