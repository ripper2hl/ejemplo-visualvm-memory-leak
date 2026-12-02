package com.perales.visualvm;

import com.perales.visualvm.model.ObjetoEnMemoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.jmx.enabled=true")
@AutoConfigureMockMvc
class DemoVisualVmApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MBeanServer mBeanServer;

    @Test
    void objetoEnMemoriaReservaUnMegabyte() {
        ObjetoEnMemoria objeto = new ObjetoEnMemoria(1, "Prueba");
        assertThat(objeto.getId()).isEqualTo(1);
        assertThat(objeto.getDescripcion()).isEqualTo("Prueba");
        assertThat(objeto.getPayload()).hasSize(1024 * 1024);
    }

    @Test
    void endpointSanoRespondeCorrectamente() throws Exception {
        mockMvc.perform(get("/sano"))
                .andExpect(status().isOk())
                .andExpect(content().string("Se crearon 50 instancias temporales de ObjetoEnMemoria (con serrucho)"));
    }

    @Test
    void endpointDbConsultaRespondeCorrectamente() throws Exception {
        mockMvc.perform(get("/db/consulta"))
                .andExpect(status().isOk())
                .andExpect(content().string("Consulta ejecutada correctamente contra H2 (resultado=1)"));
    }

    @Test
    void hikariYSpringBootActuatorRegistranMBeansEnJmx() throws Exception {
        MBeanServer platformServer = ManagementFactory.getPlatformMBeanServer();

        ObjectName hikariPool = new ObjectName("com.zaxxer.hikari:type=Pool (PoolPrincipalDB)");
        ObjectName hikariPoolConfig = new ObjectName("com.zaxxer.hikari:type=PoolConfig (PoolPrincipalDB)");

        assertThat(platformServer.isRegistered(hikariPool)).isTrue();
        assertThat(platformServer.isRegistered(hikariPoolConfig)).isTrue();
        assertThat(mBeanServer.isRegistered(new ObjectName("org.springframework.boot:type=Endpoint,name=Health")))
                .as("Actuator Health MBean debe estar registrado en JMX")
                .isTrue();
    }
}
