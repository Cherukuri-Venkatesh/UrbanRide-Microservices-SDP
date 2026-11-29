package com.klef.ms.sdp.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        String description = """
                **Project:** PS018 — Real-Time Urban Ride Dispatch & Mobility Orchestration System  
                **Course:** 24SDCS03A — SOA Programming and Microservices (KL University)  
                **Team ID:** `PS18-S-05-02`

                | Role | Student ID | Name |
                |---|---|---|
                | Team Lead | `2400032597` | **Cherukuri Venkatesh** |
                | Team Member | `2400031390` | **Shaik Farmaan** |
                | Team Member | `2400031800` | **Koppula Lohith Reddy** |
                """;

        return new OpenAPI()
                .servers(List.of(new Server().url("/")))
                .info(new Info()
                        .title("UrbanRide Microservices — API Gateway")
                        .version("1.0")
                        .description(description));
    }

    @Bean
    public SwaggerIndexTransformer indexPageTransformer(
            SwaggerUiConfigProperties swaggerUiConfig,
            SwaggerUiOAuthProperties swaggerUiOAuthProperties,
            SwaggerWelcomeCommon swaggerWelcomeCommon,
            ObjectMapperProvider objectMapperProvider) {
        return new SwaggerIndexPageTransformer(
                swaggerUiConfig, swaggerUiOAuthProperties, swaggerWelcomeCommon, objectMapperProvider) {
            @Override
            public Resource transform(HttpServletRequest request, Resource resource,
                    ResourceTransformerChain transformerChain) throws IOException {
                if (resource.getURL().toString().endsWith("/index.html")) {
                    try (InputStream is = resource.getInputStream()) {
                        String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                        String customCss = """
                                <style>
                                  .swagger-ui .topbar .topbar-wrapper {
                                    display: flex !important;
                                    flex-direction: row !important;
                                    align-items: center !important;
                                    justify-content: space-between;
                                  }
                                  .swagger-ui .topbar a {
                                    flex: 0 0 auto !important;
                                    max-width: fit-content !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper {
                                    flex: 1 1 auto !important;
                                    display: flex !important;
                                    justify-content: flex-end !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper .select-label {
                                    justify-content: flex-end !important;
                                    max-width: 460px !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper .select-label span {
                                    flex: 0 0 auto !important;
                                  }
                                  body.gw-landing-mode .swagger-ui .topbar .download-url-wrapper {
                                    display: none !important;
                                  }
                                  body.gw-landing-mode .swagger-ui .information-container ~ * {
                                    display: none !important;
                                  }
                                  body.gw-landing-mode .swagger-ui .information-container {
                                    margin-bottom: 12px !important;
                                    padding-bottom: 12px !important;
                                  }
                                  body:not(.gw-landing-mode) #urbanride-gateway-nav {
                                    display: none !important;
                                  }
                                  html.dark-mode body {
                                    background: #1c2022 !important;
                                    color: #e4e6e6 !important;
                                  }
                                  #urbanride-gateway-nav {
                                    width: 100%;
                                    max-width: 1460px;
                                    margin: 0 auto 48px auto;
                                    padding: 24px 20px 32px 20px;
                                    border-top: 1px solid rgba(59, 65, 81, 0.2);
                                    display: flex;
                                    flex-direction: column;
                                    align-items: center;
                                    text-align: center;
                                    font-family: sans-serif;
                                    background: #fafafa;
                                    color: #3b4151;
                                  }
                                  html.dark-mode #urbanride-gateway-nav {
                                    background: #1c2022;
                                    color: #e4e6e6;
                                    border-top-color: rgba(228, 230, 230, 0.16);
                                  }
                                  #urbanride-gateway-nav .gw-select-title {
                                    font-size: 16px;
                                    font-weight: 700;
                                    margin-bottom: 10px;
                                    letter-spacing: 0.02em;
                                    color: #3b4151;
                                  }
                                  html.dark-mode #urbanride-gateway-nav .gw-select-title {
                                    color: #e4e6e6;
                                  }
                                  #urbanride-big-select {
                                    width: 100%;
                                    max-width: 420px;
                                    padding: 12px 18px;
                                    font-size: 16px;
                                    font-weight: 600;
                                    border: 2px solid #62a03f;
                                    border-radius: 8px;
                                    background-color: #ffffff;
                                    color: #3b4151;
                                    cursor: pointer;
                                    outline: none;
                                    box-shadow: 0 4px 14px rgba(98, 160, 63, 0.15);
                                  }
                                  html.dark-mode #urbanride-big-select {
                                    background-color: #23282a;
                                    color: #ffffff;
                                    border-color: #89bf04;
                                  }
                                  #urbanride-big-select:focus,
                                  #urbanride-big-select:hover {
                                    border-color: #89bf04;
                                    box-shadow: 0 0 0 3px rgba(137, 191, 4, 0.25);
                                  }
                                  #urbanride-big-select option {
                                    background-color: #ffffff;
                                    color: #3b4151;
                                  }
                                  html.dark-mode #urbanride-big-select option {
                                    background-color: #23282a;
                                    color: #e4e6e6;
                                  }
                                  #urbanride-ref-urls {
                                    margin-top: 22px;
                                    width: 100%;
                                    max-width: 680px;
                                  }
                                  #urbanride-ref-urls .gw-ref-heading {
                                    font-size: 12px;
                                    text-transform: uppercase;
                                    letter-spacing: 0.06em;
                                    color: #6b7280;
                                    margin-bottom: 10px;
                                    font-weight: 600;
                                  }
                                  html.dark-mode #urbanride-ref-urls .gw-ref-heading {
                                    color: #b7bcbf;
                                  }
                                  #urbanride-ref-list {
                                    display: flex;
                                    flex-direction: column;
                                    gap: 8px;
                                  }
                                  .gw-ref-link {
                                    display: flex;
                                    align-items: center;
                                    justify-content: space-between;
                                    gap: 14px;
                                    padding: 9px 14px;
                                    border-radius: 6px;
                                    border: 1px solid #d1d5db;
                                    background: #ffffff;
                                    text-decoration: none;
                                    color: #3b4151;
                                    font-size: 13px;
                                    transition: border-color 0.15s ease, background-color 0.15s ease;
                                  }
                                  html.dark-mode .gw-ref-link {
                                    border-color: #3c4246;
                                    background: #23282a;
                                    color: #e4e6e6;
                                  }
                                  .gw-ref-link:hover {
                                    border-color: #62a03f;
                                    background: rgba(137, 191, 4, 0.08);
                                  }
                                  html.dark-mode .gw-ref-link:hover {
                                    border-color: #89bf04;
                                    background: #2b3134;
                                  }
                                  .gw-ref-name {
                                    font-weight: 700;
                                    white-space: nowrap;
                                  }
                                  .gw-ref-url {
                                    font-family: monospace;
                                    color: #1d4ed8;
                                    font-size: 12.5px;
                                    overflow: hidden;
                                    text-overflow: ellipsis;
                                    white-space: nowrap;
                                  }
                                  html.dark-mode .gw-ref-url {
                                    color: #61affe;
                                  }
                                </style>
                                </head>""";
                        String customBody = """
                                <div id="urbanride-gateway-nav">
                                  <label for="urbanride-big-select" class="gw-select-title">Select a definition</label>
                                  <select id="urbanride-big-select" aria-label="Select a definition"></select>
                                  <div id="urbanride-ref-urls">
                                    <div class="gw-ref-heading">Direct Microservice Swagger UI Dashboards (Reference)</div>
                                    <div id="urbanride-ref-list"></div>
                                  </div>
                                </div>
                                <script>
                                  (function () {
                                    var params = new URLSearchParams(window.location.search);
                                    var initialPrimary = params.get("urls.primaryName");
                                    if (!initialPrimary || initialPrimary === "API Gateway") {
                                      document.body.classList.add("gw-landing-mode");
                                    }

                                    var bigSelect = document.getElementById("urbanride-big-select");
                                    var refList = document.getElementById("urbanride-ref-list");
                                    if (refList) {
                                      var proto = window.location.protocol;
                                      var host = window.location.hostname;
                                      var services = [
                                        { name: "User Service", port: "9001" },
                                        { name: "Ride Service", port: "9002" },
                                        { name: "Driver Service", port: "9003" }
                                      ];
                                      services.forEach(function (svc) {
                                        var url = proto + "//" + host + ":" + svc.port + "/swagger-ui/index.html";
                                        var a = document.createElement("a");
                                        a.className = "gw-ref-link";
                                        a.href = url;
                                        a.target = "_blank";
                                        a.rel = "noopener noreferrer";
                                        var nameSpan = document.createElement("span");
                                        nameSpan.className = "gw-ref-name";
                                        nameSpan.textContent = svc.name;
                                        var urlSpan = document.createElement("span");
                                        urlSpan.className = "gw-ref-url";
                                        urlSpan.textContent = url;
                                        a.appendChild(nameSpan);
                                        a.appendChild(urlSpan);
                                        refList.appendChild(a);
                                      });
                                    }

                                    function isGatewaySelected(sel) {
                                      if (!sel || !sel.options || sel.selectedIndex < 0) return true;
                                      var opt = sel.options[sel.selectedIndex];
                                      return sel.value === "/v3/api-docs" || (opt && opt.text === "API Gateway");
                                    }

                                    function syncFromNative() {
                                      var nativeSelect = document.querySelector("#swagger-ui select#select");
                                      if (!nativeSelect || !bigSelect) return;

                                      var optionsChanged = bigSelect.options.length !== nativeSelect.options.length;
                                      if (!optionsChanged) {
                                        for (var i = 0; i < nativeSelect.options.length; i++) {
                                          if (bigSelect.options[i].value !== nativeSelect.options[i].value ||
                                              bigSelect.options[i].text !== nativeSelect.options[i].text) {
                                            optionsChanged = true;
                                            break;
                                          }
                                        }
                                      }
                                      if (optionsChanged) {
                                        bigSelect.innerHTML = "";
                                        for (var j = 0; j < nativeSelect.options.length; j++) {
                                          var srcOpt = nativeSelect.options[j];
                                          var opt = document.createElement("option");
                                          opt.value = srcOpt.value;
                                          opt.text = srcOpt.text;
                                          bigSelect.appendChild(opt);
                                        }
                                      }
                                      if (bigSelect.value !== nativeSelect.value) {
                                        bigSelect.value = nativeSelect.value;
                                      }
                                      document.body.classList.toggle("gw-landing-mode", isGatewaySelected(nativeSelect));
                                    }

                                    if (bigSelect) {
                                      bigSelect.addEventListener("change", function () {
                                        var nativeSelect = document.querySelector("#swagger-ui select#select");
                                        if (!nativeSelect) return;
                                        var setter = Object.getOwnPropertyDescriptor(HTMLSelectElement.prototype, "value").set;
                                        setter.call(nativeSelect, bigSelect.value);
                                        nativeSelect.dispatchEvent(new Event("change", { bubbles: true }));
                                        document.body.classList.toggle("gw-landing-mode", isGatewaySelected(nativeSelect));
                                      });
                                    }

                                    document.addEventListener("change", function (e) {
                                      if (e.target && e.target.id === "select") {
                                        syncFromNative();
                                      }
                                    });

                                    var root = document.getElementById("swagger-ui");
                                    if (root && typeof MutationObserver !== "undefined") {
                                      var observer = new MutationObserver(syncFromNative);
                                      observer.observe(root, { childList: true, subtree: true });
                                    }
                                    syncFromNative();
                                  })();
                                </script>
                                </body>""";
                        html = html.replace("</head>", customCss).replace("</body>", customBody);
                        return new TransformedResource(resource, html.getBytes(StandardCharsets.UTF_8));
                    }
                }
                return super.transform(request, resource, transformerChain);
            }
        };
    }
}
