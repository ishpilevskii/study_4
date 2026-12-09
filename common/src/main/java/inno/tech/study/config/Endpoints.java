package inno.tech.study.config;

/**
 * Сборка путей API из конфига (Owner default-методы на прокси ненадёжны).
 */
public final class Endpoints {

    private Endpoints() {
    }

    public static String goodsById(ProjectConfig config, int id) {
        return config.getEndpointGoodsById().replace("{id}", String.valueOf(id));
    }
}
