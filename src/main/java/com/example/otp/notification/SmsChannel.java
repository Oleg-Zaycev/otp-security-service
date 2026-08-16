package com.example.otp.notification;

import org.jsmpp.bean.BindType;
import org.jsmpp.bean.DataCodings;
import org.jsmpp.bean.ESMClass;
import org.jsmpp.bean.NumberingPlanIndicator;
import org.jsmpp.bean.RegisteredDelivery;
import org.jsmpp.bean.SMSCDeliveryReceipt;
import org.jsmpp.bean.TypeOfNumber;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Component
public class SmsChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(SmsChannel.class);

    private String host;
    private int port;
    private String systemId;
    private String password;
    private String systemType;
    private String sourceAddr;

    private Properties loadConfig() {
        try {
            Properties props = new Properties();
            props.load(SmsChannel.class.getClassLoader()
                    .getResourceAsStream("sms.properties"));
            return props;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load sms configuration", e);
        }
    }

    @Override
    public String name() {
        return "SMS";
    }

    @Override
    public void send(String destination, String code) {
        if (host == null) {
            Properties config = loadConfig();
            host = config.getProperty("smpp.host");
            port = Integer.parseInt(config.getProperty("smpp.port"));
            systemId = config.getProperty("smpp.system_id");
            password = config.getProperty("smpp.password");
            systemType = config.getProperty("smpp.system_type");
            sourceAddr = config.getProperty("smpp.source_addr");
        }

        SMPPSession session = new SMPPSession();
        try {
            BindParameter bindParameter = new BindParameter(
                    BindType.BIND_TX,
                    systemId,
                    password,
                    systemType,
                    TypeOfNumber.INTERNATIONAL,
                    NumberingPlanIndicator.ISDN,
                    sourceAddr
            );

            session.connectAndBind(host, port, bindParameter);

            session.submitShortMessage(
                    systemType, TypeOfNumber.INTERNATIONAL, NumberingPlanIndicator.ISDN, sourceAddr,
                    TypeOfNumber.INTERNATIONAL, NumberingPlanIndicator.ISDN, destination,
                    new ESMClass(), (byte) 0, (byte) 1, null, null,
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT), (byte) 0,
                    DataCodings.ZERO, (byte) 0,
                    ("Your code: " + code).getBytes(StandardCharsets.UTF_8)
            );

            log.info("OTP SMS sent to {}", destination);
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", destination, e.getMessage());
        } finally {
            try {
                session.unbindAndClose();
            } catch (Exception ignored) {
            }
        }
    }
}
