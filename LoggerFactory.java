import java.util.ArrayList;
import java.util.List;


public class LoggerFactory {

    private Config config;
    // log.* keys that were not in the config file (we warn about them later)
    private List<String> missingKeys = new ArrayList<>();

    public LoggerFactory(Config config){
        this.config=config;
    }

    // reads a key; if it is missing, remembers it and uses the default value
    private String read(String key, String defaultValue){
        String value = config.get(key);
        if(value == null){
            missingKeys.add(key + " (using default '" + defaultValue + "')");
            return defaultValue;
        }
        return value;
    }

    public Logger  create(String name){
        missingKeys.clear();

        String levelValue=read("log.level", "INFO");
        LogLevel level;
        try {
            level = LogLevel.valueOf(levelValue.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // valueOf("LOUD") fails -> the config is wrong, so we stop with a clear message
            throw new ConfigException("Unknown log.level: " + levelValue
                    + " (use TRACE, INFO, WARN or ERROR)");
        }

        String formatValue= read("log.format", "pattern");
         Formatter formatter;

    switch (formatValue.trim().toLowerCase()) {

    case "pattern":
        String pattern = read(
            "log.pattern",
            "[%t] [%l] %n: %m"
        );

        formatter = new PatternFormatter(pattern);
        break;

    case "json":
        formatter = new JsonFormatter();
        break;

    default:
        throw new ConfigException(
            "Unsupported formatter: " + formatValue
        );
}

    String sinksValue = read("log.sinks", "console");

    String[] sinkNames = sinksValue.split(",");

    List<Sink> sinks = new ArrayList<>();

    for (String sinkName : sinkNames) {

        switch (sinkName.trim().toLowerCase()) {

            case "console":
                sinks.add(new ConsoleSink());
                break;

            case "file":
                String filename = read("log.file", "app.log");
                sinks.add(new FileSink(filename));
                break;

            default:
                throw new ConfigException(
                    "Unsupported sink: " + sinkName.trim()
                );
        }
    }
    Sink finalSink;

    if (sinks.size() == 1) {
        finalSink = sinks.get(0);
    } else {
        finalSink = new MultiSkink(sinks);
    }

    Logger logger=new Logger(name, level, formatter, finalSink);

    // now the logger exists, so we can WARN about the missing keys
    for (String key : missingKeys) {
        logger.warn("Config key % is missing", key);
    }
       return logger;

    }
}
