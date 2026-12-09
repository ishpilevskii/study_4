package inno.tech.study.config;

import org.aeonbits.owner.ConfigFactory;

/**
 * Единая точка входа в конфиг (модуль common).
 */
public final class ConfigProvider {

    public static final ProjectConfig CONFIG = ConfigFactory.create(ProjectConfig.class);

    static {
        printPublicParameters();
    }

    private ConfigProvider() {
    }

    private static void printPublicParameters() {
        System.out.println("========== Параметры из config.properties (common) ==========");
        System.out.println("stand.url = " + CONFIG.getStandUrl());
        System.out.println("api.url = " + CONFIG.getApiUrl());
        System.out.println("element.timeout.ms = " + CONFIG.getElementTimeoutMs());
        System.out.println("browser = " + CONFIG.getBrowser());
        System.out.println("logging.mode = " + CONFIG.getLoggingMode());
        System.out.println("starter.product.name = " + CONFIG.getStarterProductName());
        System.out.println("starter.product.price = " + CONFIG.getStarterProductPrice());
        System.out.println("=============================================================");
    }
}
