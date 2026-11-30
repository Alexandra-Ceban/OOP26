public class ChooseReader {
     public static CarReader forFile(String fileName) {
        if (fileName.endsWith(".txt")) return new LinesCarReader(fileName);
        
        throw new IllegalArgumentException("Unsupported file type: " + fileName);

        if (fileName.endsWith(".json")) return new JsonCarReader(fileName);
     
        throw new IllegalArgumentException("Unsupported file type: " + fileName);
    }
}
