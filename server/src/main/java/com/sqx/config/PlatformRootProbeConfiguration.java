package com.sqx.config;

import org.apache.catalina.Container;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 平台根路径探针：context-path 为 /sqx_fast 时，为挂机探测提供 GET / 与 /actuator/health 存活检查。
 */
@Configuration
public class PlatformRootProbeConfiguration {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> platformRootProbeCustomizer() {
        return factory -> factory.addContextCustomizers(appContext -> {
            Container parent = appContext.getParent();
            if (parent == null || parent.findChild("") != null) {
                return;
            }
            StandardContext rootContext = new StandardContext();
            rootContext.setPath("");
            rootContext.addLifecycleListener(new Tomcat.FixContextListener());
            Tomcat.addServlet(rootContext, "platformRootProbe", new HttpServlet() {
                @Override
                protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().write("{\"status\":\"UP\",\"contextPath\":\"/sqx_fast\"}");
                }
            });
            rootContext.addServletMappingDecoded("/", "platformRootProbe");
            rootContext.addServletMappingDecoded("/actuator/health", "platformRootProbe");
            parent.addChild(rootContext);
        });
    }
}
