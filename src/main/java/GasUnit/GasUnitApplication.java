package GasUnit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class GasUnitApplication {

//     url: jdbc:oracle:thin:@10.89.3.43:1523:DEVPRO
//     username: Production
//     password: XN_devp@1q0o2w9i3e8u
    public static void main(String[] args) {
        SpringApplication.run(GasUnitApplication.class, args);
    }

}
