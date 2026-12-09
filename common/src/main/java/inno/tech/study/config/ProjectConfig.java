package inno.tech.study.config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources("classpath:config.properties")
public interface ProjectConfig extends Config {

    @Key("stand.url")
    String getStandUrl();

    @Key("api.url")
    String getApiUrl();

    @Key("element.timeout.ms")
    long getElementTimeoutMs();

    @Key("browser")
    String getBrowser();

    @Key("logging.mode")
    String getLoggingMode();

    @Key("admin.username")
    String getAdminUsername();

    @Key("admin.password")
    String getAdminPassword();

    @Key("starter.product.name")
    String getStarterProductName();

    @Key("starter.product.price")
    String getStarterProductPrice();

    @Key("endpoint.goods.add")
    String getEndpointGoodsAdd();

    @Key("endpoint.goods.list")
    String getEndpointGoodsList();

    @Key("endpoint.goods.by.id")
    String getEndpointGoodsById();

    @Key("admin.path")
    String getAdminPath();

    @Key("storefront.path")
    String getStorefrontPath();
}

