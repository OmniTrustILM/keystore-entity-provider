package com.otilm.provider.entity.keystore;

import com.otilm.provider.entity.keystore.command.KeystoreCertificate;
import com.otilm.provider.entity.keystore.util.KeystoreResponseUtil;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class KeystoreResponseTest {

    private static final String RESPONSE = """
            Keystore type: jks
            Keystore provider: SUN

            Your keystore contains 3 entries

            Alias name: letsencrypt
            Creation date: Nov 16, 2019
            Entry type: trustedCertEntry

            -----BEGIN CERTIFICATE-----
            MIIEkjCCA3qgAwIBAgIQCgFBQgAAAVOFc2oLheynCDANBgkqhkiG9w0BAQsFADA/
            MSQwIgYDVQQKExtEaWdpdGFsIFNpZ25hdHVyZSBUcnVzdCBDby4xFzAVBgNVBAMT
            DkRTVCBSb290IENBIFgzMB4XDTE2MDMxNzE2NDA0NloXDTIxMDMxNzE2NDA0Nlow
            SjELMAkGA1UEBhMCVVMxFjAUBgNVBAoTDUxldCdzIEVuY3J5cHQxIzAhBgNVBAMT
            GkxldCdzIEVuY3J5cHQgQXV0aG9yaXR5IFgzMIIBIjANBgkqhkiG9w0BAQEFAAOC
            AQ8AMIIBCgKCAQEAnNMM8FrlLke3cl03g7NoYzDq1zUmGSXhvb418XCSL7e4S0EF
            q6meNQhY7LEqxGiHC6PjdeTm86dicbp5gWAf15Gan/PQeGdxyGkOlZHP/uaZ6WA8
            SMx+yk13EiSdRxta67nsHjcAHJyse6cF6s5K671B5TaYucv9bTyWaN8jKkKQDIZ0
            Z8h/pZq4UmEUEz9l6YKHy9v6Dlb2honzhT+Xhq+w3Brvaw2VFn3EK6BlspkENnWA
            a6xK8xuQSXgvopZPKiAlKQTGdMDQMc2PMTiVFrqoM7hD8bEfwzB/onkxEz0tNvjj
            /PIzark5McWvxI0NHWQWM6r6hCm21AvA2H3DkwIDAQABo4IBfTCCAXkwEgYDVR0T
            AQH/BAgwBgEB/wIBADAOBgNVHQ8BAf8EBAMCAYYwfwYIKwYBBQUHAQEEczBxMDIG
            CCsGAQUFBzABhiZodHRwOi8vaXNyZy50cnVzdGlkLm9jc3AuaWRlbnRydXN0LmNv
            bTA7BggrBgEFBQcwAoYvaHR0cDovL2FwcHMuaWRlbnRydXN0LmNvbS9yb290cy9k
            c3Ryb290Y2F4My5wN2MwHwYDVR0jBBgwFoAUxKexpHsscfrb4UuQdf/EFWCFiRAw
            VAYDVR0gBE0wSzAIBgZngQwBAgEwPwYLKwYBBAGC3xMBAQEwMDAuBggrBgEFBQcC
            ARYiaHR0cDovL2Nwcy5yb290LXgxLmxldHNlbmNyeXB0Lm9yZzA8BgNVHR8ENTAz
            MDGgL6AthitodHRwOi8vY3JsLmlkZW50cnVzdC5jb20vRFNUUk9PVENBWDNDUkwu
            Y3JsMB0GA1UdDgQWBBSoSmpjBH3duubRObemRWXv86jsoTANBgkqhkiG9w0BAQsF
            AAOCAQEA3TPXEfNjWDjdGBX7CVW+dla5cEilaUcne8IkCJLxWh9KEik3JHRRHGJo
            uM2VcGfl96S8TihRzZvoroed6ti6WqEBmtzw3Wodatg+VyOeph4EYpr/1wXKtx8/
            wApIvJSwtmVi4MFU5aMqrSDE6ea73Mj2tcMyo5jMd6jmeWUHK8so/joWUoHOUgwu
            X4Po1QYz+3dszkDqMp4fklxBwXRsW10KXzPMTZ+sOPAveyxindmjkW8lGy+QsRlG
            PfZ+G6Z6h7mjem0Y+iWlkYcV4PIWL1iwBi8saCbGS5jN2p8M+X+Q7UNKEkROb3N6
            KOqkqm57TH2H3eDJAkSnh6/DNFu0Qg==
            -----END CERTIFICATE-----


            *******************************************
            *******************************************


            Alias name: letsencryptcert
            Creation date: Nov 16, 2019
            Entry type: trustedCertEntry

            -----BEGIN CERTIFICATE-----
            MIIFcTCCBFmgAwIBAgISAyeoQB+VVtFW7aIlaxbbC90WMA0GCSqGSIb3DQEBCwUA
            MEoxCzAJBgNVBAYTAlVTMRYwFAYDVQQKEw1MZXQncyBFbmNyeXB0MSMwIQYDVQQD
            ExpMZXQncyBFbmNyeXB0IEF1dGhvcml0eSBYMzAeFw0xOTExMTYxMjQ3MzNaFw0y
            MDAyMTQxMjQ3MzNaMB0xGzAZBgNVBAMTEmxhYjAxLjNrZXkuY29tcGFueTCCASIw
            DQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAKt8hJSHW5XtgFEBpAYzSOZL0m52
            /reCljycBANvUzj+Eu+/yehTZgX2bs9+gInngnwENTBfD9SdAVyEKm5VhCtRNgy2
            8OcjAfywI+rJfN9S4riW16O2bO2enLsVOVbtirgNJsjaCaJ6e7yjWdRhSUady6gL
            n8870NeaSqCngYdC9YLs82ZYaVwh6glGJnib8iL/OzJF+KICxwNIGdbyKGoFneDR
            1NXVDCoSJ5HObhbkYQeSJSjssI3ubW3Exr0vRZ3fhAy9Jd19IsFnNfjebBmcn0Mm
            QIOJBYk4RnQ81r/BBb5entfSK2AywyNCIXTynpI6sWnhhKPmD5MsdiLZF1cCAwEA
            AaOCAnwwggJ4MA4GA1UdDwEB/wQEAwIFoDAdBgNVHSUEFjAUBggrBgEFBQcDAQYI
            KwYBBQUHAwIwDAYDVR0TAQH/BAIwADAdBgNVHQ4EFgQUouvsU1fpmDwRnipgBhGt
            XlorIwowHwYDVR0jBBgwFoAUqEpqYwR93brm0Tm3pkVl7/Oo7KEwbwYIKwYBBQUH
            AQEEYzBhMC4GCCsGAQUFBzABhiJodHRwOi8vb2NzcC5pbnQteDMubGV0c2VuY3J5
            cHQub3JnMC8GCCsGAQUFBzAChiNodHRwOi8vY2VydC5pbnQteDMubGV0c2VuY3J5
            cHQub3JnLzAyBgNVHREEKzApghJsYWIwMS4za2V5LmNvbXBhbnmCE3NzZGVtby4z
            a2V5LmNvbXBhbnkwTAYDVR0gBEUwQzAIBgZngQwBAgEwNwYLKwYBBAGC3xMBAQEw
            KDAmBggrBgEFBQcCARYaaHR0cDovL2Nwcy5sZXRzZW5jcnlwdC5vcmcwggEEBgor
            BgEEAdZ5AgQCBIH1BIHyAPAAdwDwlaRZ8gDRgkAQLS+TiI6tS/4dR+OZ4dA0prCo
            qo6ycwAAAW50eAkAAAAEAwBIMEYCIQD2+WtHbimME4bp8XUUnF0g2hVFp8FVHXyH
            4VUCwU6HzgIhAKECmgq1tIQbEPoSnnZrJ4AbT0MFOgjBg2ICsXArkJArAHUAsh4F
            zIuizYogTodm+Su5iiUgZ2va+nDnsklTLe+LkF4AAAFudHgI8QAABAMARjBEAiAY
            OarmYNsMV6tNoEI9II/xHuwVP3TRZ4rmjveRazryUAIgGVsBXl2NTZY8aTeoLbej
            1QNgVlK8STG+DwRt+rTCb2AwDQYJKoZIhvcNAQELBQADggEBACsHc0PHweBP9zGN
            Oz3oqg+najT7jApupTFSIRi4x5EOdxNKcu79n6nWZuVlMaflkzaKVQ6Ega2+Ag/5
            QgVfj9XbBlgCK1GfMN9zLYlwSKk6nof3aWBSlzlAx93Eu+poqiIdrmMNkHD819DW
            mZsritaQwXsTlNpf3HXggZIsnJNs8yLGEH9Lt0h+4WJXHhAPjp+fuYDGsKai3Zuc
            0BF1WyE4QStBjW751rDNDWL8H6ywCj6S9leIpHtZVCoRE98h3Qz/r43cBpNwlIuX
            O1aRg/kJeSwlncq0vJ1h8hFDHoddyBtrZGXfumpPz287toYnMpJx1EsOOm8Mhe/U
            cWgt2Uc=
            -----END CERTIFICATE-----


            *******************************************
            *******************************************


            Alias name: managementca
            Creation date: May 8, 2019
            Entry type: trustedCertEntry

            -----BEGIN CERTIFICATE-----
            MIIFcDCCA1igAwIBAgIUQ8qEcLshApVCEh1+wrszGBW9mHEwDQYJKoZIhvcNAQEL
            BQAwNjEWMBQGA1UEAwwNTWFuYWdlbWVudCBDQTEcMBoGA1UECgwTM0tleSBDb21w
            YW55IHMuci5vLjAeFw0xOTA1MDgxMjUxNTZaFw0yOTA1MDUxMjUxNTZaMDYxFjAU
            BgNVBAMMDU1hbmFnZW1lbnQgQ0ExHDAaBgNVBAoMEzNLZXkgQ29tcGFueSBzLnIu
            by4wggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQDZ3+k1GPIGkimNd9ME
            w9cWCYYzUh11mv5NVJsw+uRbzxQsP7oqeQQdMxHqhSP0eGg6UxqQ6PQSCCkHvMtr
            pFGX+eMZuB/z1vFodHdBCUTNOUr6c0c+wMGuhJoYPAwY/OW5YDrw6r1oxtKbbD7H
            MOPE1tt5twGQTuy4BBQEWp/SSHs39UoDtLqbLwzuekv1GcQxCjWpHjX5fIbIf7JZ
            fXrQ8WnMkHInbow9tQIAOtKyDJ32Y2DUSgK4v1zp0UtnABXBaVyih3am/Sghv6RL
            jP0xEnWpRtAt4HqtSFFMVCEkgqIEU7Ev9eTuGJvy76lvvrPpr5dow35FWz8tZcPw
            PwXKMqaHRPPIjS3HDKi/BOmqOGpnANcJyn4X+/NsOTNkIXLAj9H5t4deQR4jckSw
            NcPeh/5zXgqmPU5GLhhis+zu0TxfMKuEovXHOWlfiyU4Xzx6MAsjb9dPRqjR2ku7
            TNc9megR7yDV809eOa6M5roVZB2L71/rKKkzLS/u9kImShhtqlxQ9XckN0Op2Gpp
            PYIO8rzmZHzCv+gb/NIeVZ+UbTIbANA3NYXWjJlMzgyf/Dub0vZbhRxLpKRcziOZ
            N8STB8p+d6kChct1u10SZwQglMUM8WPo8t+CHPw/AvApdwD2z45CktFiR6V83gqv
            qGdDkaCg/CdpnzltHN/Zr4NDpwIDAQABo3YwdDAPBgNVHRMBAf8EBTADAQH/MB8G
            A1UdIwQYMBaAFNSuk5EY8MsHAKr7hYgWlF7vvWIzMBEGA1UdIAQKMAgwBgYEVR0g
            ADAdBgNVHQ4EFgQU1K6TkRjwywcAqvuFiBaUXu+9YjMwDgYDVR0PAQH/BAQDAgGG
            MA0GCSqGSIb3DQEBCwUAA4ICAQDZZN0oD9kIZ3puvGAcxwGKZ1DNCNtnNut5k4E+
            hBJc5TnMskfyM2drMi0vFvFXXJlu5NBprS0jw+x6XHYTC6BXwe4LwZib/Yr/6ROv
            73nC/ecJK2w2n6PIWehs7qwigakzh1tf8iypj8kTl2taMMEgzO7bF9CgLQnm0eVj
            uPzvRRSsZ0dbBisKwkOTpt9aYG/WsuLZ7LmFKBvpVSvJJBYmgGmeqkx0Pijdg9PE
            kUP3Ek2tN5DoOFQzlPicujZ5p3akfTG4L2PNuZWf52zmY5sXmxEr0zoyeuXrIM42
            4c5qvh82yvP2M2AXty8s2O1jW11snemSLPVhxsnUlfMqic8rfO0QTPJg3WU/SmHp
            vmcyzUGpwYfm1wdOS2e9Ow5fSxR6TyHc14Lox4yXCLzGkPdBPcj8jG1qJ9Pqkwpa
            z9hGC3elTd3TDCocDRlrz6OQfE4j1OKCeaiuHCjZO3v3e0VxWh7T9Synez/thxi/
            UPKBL8Gh103AUCOQYGJkIdIKSyQusnfxCj93YE5cJUC9rPfrqe1Rjct3nGNj5E5w
            nVwU4HtvosPw6mGtPuUNA3fhvntZN+P+1hi9+322s1s0ttdBYjIYNKVRqiuGB8NH
            4xX8R6husmmRbOI1OFdtaruc30rSo1Y3/iYWdWaA1zokkYOztcjbffoznZlIBawm
            if4oKw==
            -----END CERTIFICATE-----


            *******************************************
            *******************************************""";

    private static final String RESPONSE_WITH_CHAIN = """
            Keystore type: jks
            Keystore provider: SUN

            Your keystore contains 2 entries

            Alias name: cacert
            Creation date: May 10, 2021
            Entry type: trustedCertEntry

            -----BEGIN CERTIFICATE-----
            MIIFcDCCA1igAwIBAgIUQ8qEcLshApVCEh1+wrszGBW9mHEwDQYJKoZIhvcNAQEL
            BQAwNjEWMBQGA1UEAwwNTWFuYWdlbWVudCBDQTEcMBoGA1UECgwTM0tleSBDb21w
            YW55IHMuci5vLjAeFw0xOTA1MDgxMjUxNTZaFw0yOTA1MDUxMjUxNTZaMDYxFjAU
            BgNVBAMMDU1hbmFnZW1lbnQgQ0ExHDAaBgNVBAoMEzNLZXkgQ29tcGFueSBzLnIu
            by4wggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQDZ3+k1GPIGkimNd9ME
            w9cWCYYzUh11mv5NVJsw+uRbzxQsP7oqeQQdMxHqhSP0eGg6UxqQ6PQSCCkHvMtr
            pFGX+eMZuB/z1vFodHdBCUTNOUr6c0c+wMGuhJoYPAwY/OW5YDrw6r1oxtKbbD7H
            MOPE1tt5twGQTuy4BBQEWp/SSHs39UoDtLqbLwzuekv1GcQxCjWpHjX5fIbIf7JZ
            fXrQ8WnMkHInbow9tQIAOtKyDJ32Y2DUSgK4v1zp0UtnABXBaVyih3am/Sghv6RL
            jP0xEnWpRtAt4HqtSFFMVCEkgqIEU7Ev9eTuGJvy76lvvrPpr5dow35FWz8tZcPw
            PwXKMqaHRPPIjS3HDKi/BOmqOGpnANcJyn4X+/NsOTNkIXLAj9H5t4deQR4jckSw
            NcPeh/5zXgqmPU5GLhhis+zu0TxfMKuEovXHOWlfiyU4Xzx6MAsjb9dPRqjR2ku7
            TNc9megR7yDV809eOa6M5roVZB2L71/rKKkzLS/u9kImShhtqlxQ9XckN0Op2Gpp
            PYIO8rzmZHzCv+gb/NIeVZ+UbTIbANA3NYXWjJlMzgyf/Dub0vZbhRxLpKRcziOZ
            N8STB8p+d6kChct1u10SZwQglMUM8WPo8t+CHPw/AvApdwD2z45CktFiR6V83gqv
            qGdDkaCg/CdpnzltHN/Zr4NDpwIDAQABo3YwdDAPBgNVHRMBAf8EBTADAQH/MB8G
            A1UdIwQYMBaAFNSuk5EY8MsHAKr7hYgWlF7vvWIzMBEGA1UdIAQKMAgwBgYEVR0g
            ADAdBgNVHQ4EFgQU1K6TkRjwywcAqvuFiBaUXu+9YjMwDgYDVR0PAQH/BAQDAgGG
            MA0GCSqGSIb3DQEBCwUAA4ICAQDZZN0oD9kIZ3puvGAcxwGKZ1DNCNtnNut5k4E+
            hBJc5TnMskfyM2drMi0vFvFXXJlu5NBprS0jw+x6XHYTC6BXwe4LwZib/Yr/6ROv
            73nC/ecJK2w2n6PIWehs7qwigakzh1tf8iypj8kTl2taMMEgzO7bF9CgLQnm0eVj
            uPzvRRSsZ0dbBisKwkOTpt9aYG/WsuLZ7LmFKBvpVSvJJBYmgGmeqkx0Pijdg9PE
            kUP3Ek2tN5DoOFQzlPicujZ5p3akfTG4L2PNuZWf52zmY5sXmxEr0zoyeuXrIM42
            4c5qvh82yvP2M2AXty8s2O1jW11snemSLPVhxsnUlfMqic8rfO0QTPJg3WU/SmHp
            vmcyzUGpwYfm1wdOS2e9Ow5fSxR6TyHc14Lox4yXCLzGkPdBPcj8jG1qJ9Pqkwpa
            z9hGC3elTd3TDCocDRlrz6OQfE4j1OKCeaiuHCjZO3v3e0VxWh7T9Synez/thxi/
            UPKBL8Gh103AUCOQYGJkIdIKSyQusnfxCj93YE5cJUC9rPfrqe1Rjct3nGNj5E5w
            nVwU4HtvosPw6mGtPuUNA3fhvntZN+P+1hi9+322s1s0ttdBYjIYNKVRqiuGB8NH
            4xX8R6husmmRbOI1OFdtaruc30rSo1Y3/iYWdWaA1zokkYOztcjbffoznZlIBawm
            if4oKw==
            -----END CERTIFICATE-----


            *******************************************
            *******************************************


            Alias name: lab01.3key.company
            Creation date: May 10, 2021
            Entry type: PrivateKeyEntry
            Certificate chain length: 2
            Certificate[1]:
            -----BEGIN CERTIFICATE-----
            MIIElTCCAn2gAwIBAgIUJUklMtjmXOXa3im4mB044JbEKNQwDQYJKoZIhvcNAQEL
            BQAwNjEWMBQGA1UEAwwNTWFuYWdlbWVudCBDQTEcMBoGA1UECgwTM0tleSBDb21w
            YW55IHMuci5vLjAeFw0yMTA1MTAwNzE3MDZaFw0yMzA1MTAwNzE3MDVaMDsxGzAZ
            BgNVBAMMEmxhYjAxLjNrZXkuY29tcGFueTEcMBoGA1UECgwTM0tleSBDb21wYW55
            IHMuci5vLjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAKYiVyZW23V+
            BP59/RQ+EM5MpDVJwNg1q0zUmLoItUKHNYLBGNVYGOdDQA5eEkZ905oeZIaQJ7g7
            6N2yMrzDgSdlriAccWkK2OTRqube9v/G+185TgkYUhzR9vS/izZR5yWh8rDxt81K
            0iKmpG6HV3P9PbNcoYVQIIbzdYTd/JfGr8rLCRMULdAWJXyLJaZ7oQNk/LsHvzFx
            9n6IfrAovSVqDkjn8Hm6nFHtSnAt3VQc9/8eFzNgtTdiPq9AuKLB3GhP5rMsa4p2
            BYhyx5Hk3PbFvUKzIje/ExeadHNqJcT7wGHltNTlRXZMiHLASz6oYXgdd6Yo9Sp0
            kKCISIPlotMCAwEAAaOBlTCBkjAMBgNVHRMBAf8EAjAAMB8GA1UdIwQYMBaAFNSu
            k5EY8MsHAKr7hYgWlF7vvWIzMB0GA1UdEQQWMBSCEmxhYjAxLjNrZXkuY29tcGFu
            eTATBgNVHSUEDDAKBggrBgEFBQcDATAdBgNVHQ4EFgQUI8knt72/swFL2cNcxBqt
            Lm4+UE0wDgYDVR0PAQH/BAQDAgWgMA0GCSqGSIb3DQEBCwUAA4ICAQAOjtMX2XfR
            ufScV6BleQgIKL1TZ7iuwNYkXKBBwAgcHBsbuOlc5KGeovfhIFr8l8gIHpZ2fG4+
            iaOTw6Y1URUOTUsKcmrRhb75aBRF+GTGRoPGNgKuzUmtUkSr7yZQyMHOpTfDZyLm
            a22RRuIHZCQMhd+No9LmzMDHorG8bhPWVObenIjdW//2bF27z0gwQuCV2PrPkJsh
            4J1+99RJW0vR0HSF1rpoVQfteXR+1orr0ETRScSLIWYqZpm1sUhJzT+U8GFsin1t
            g5Kua0dxCB2I1nzvemZVMPqrj/BgthWdo2z1s9bLEcTJsDy1gfIIQ65PimJsOwjA
            qlZa2eTbFBS7LuXcrZdc5/rhvuLR6oyY/sVZ/YuE+2rtWrk9YbpQUlmlu68kUvRy
            oI25mLTGgBrWcPBWOxOKaN35inpkvZ+NPgfD+Bwsypwv08KkYlfnyTWvoqqXf5ge
            nn6w0bSVeMyOxzs5YfnQnFqvd3AIkSN+1B8bKb+kdUZ+6d4/ipv3Gm5HalxnpSGY
            /cQAvuAlF+7iGtpppDfAXh8MbwJonOObxe6wcY14mvZgqSYHZ+ls+9kTanwWSAvB
            T6PBT4ZLIs6RjVUSWpcrf4VJ5kgE3ESDpf9h4BYrYus41FpwB6MYIGbN9dvl6P9w
            pWGBD4WD+8ffbnGmo10YMp56GTCn5xCwKQ==
            -----END CERTIFICATE-----
            Certificate[2]:
            -----BEGIN CERTIFICATE-----
            MIIFcDCCA1igAwIBAgIUQ8qEcLshApVCEh1+wrszGBW9mHEwDQYJKoZIhvcNAQEL
            BQAwNjEWMBQGA1UEAwwNTWFuYWdlbWVudCBDQTEcMBoGA1UECgwTM0tleSBDb21w
            YW55IHMuci5vLjAeFw0xOTA1MDgxMjUxNTZaFw0yOTA1MDUxMjUxNTZaMDYxFjAU
            BgNVBAMMDU1hbmFnZW1lbnQgQ0ExHDAaBgNVBAoMEzNLZXkgQ29tcGFueSBzLnIu
            by4wggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQDZ3+k1GPIGkimNd9ME
            w9cWCYYzUh11mv5NVJsw+uRbzxQsP7oqeQQdMxHqhSP0eGg6UxqQ6PQSCCkHvMtr
            pFGX+eMZuB/z1vFodHdBCUTNOUr6c0c+wMGuhJoYPAwY/OW5YDrw6r1oxtKbbD7H
            MOPE1tt5twGQTuy4BBQEWp/SSHs39UoDtLqbLwzuekv1GcQxCjWpHjX5fIbIf7JZ
            fXrQ8WnMkHInbow9tQIAOtKyDJ32Y2DUSgK4v1zp0UtnABXBaVyih3am/Sghv6RL
            jP0xEnWpRtAt4HqtSFFMVCEkgqIEU7Ev9eTuGJvy76lvvrPpr5dow35FWz8tZcPw
            PwXKMqaHRPPIjS3HDKi/BOmqOGpnANcJyn4X+/NsOTNkIXLAj9H5t4deQR4jckSw
            NcPeh/5zXgqmPU5GLhhis+zu0TxfMKuEovXHOWlfiyU4Xzx6MAsjb9dPRqjR2ku7
            TNc9megR7yDV809eOa6M5roVZB2L71/rKKkzLS/u9kImShhtqlxQ9XckN0Op2Gpp
            PYIO8rzmZHzCv+gb/NIeVZ+UbTIbANA3NYXWjJlMzgyf/Dub0vZbhRxLpKRcziOZ
            N8STB8p+d6kChct1u10SZwQglMUM8WPo8t+CHPw/AvApdwD2z45CktFiR6V83gqv
            qGdDkaCg/CdpnzltHN/Zr4NDpwIDAQABo3YwdDAPBgNVHRMBAf8EBTADAQH/MB8G
            A1UdIwQYMBaAFNSuk5EY8MsHAKr7hYgWlF7vvWIzMBEGA1UdIAQKMAgwBgYEVR0g
            ADAdBgNVHQ4EFgQU1K6TkRjwywcAqvuFiBaUXu+9YjMwDgYDVR0PAQH/BAQDAgGG
            MA0GCSqGSIb3DQEBCwUAA4ICAQDZZN0oD9kIZ3puvGAcxwGKZ1DNCNtnNut5k4E+
            hBJc5TnMskfyM2drMi0vFvFXXJlu5NBprS0jw+x6XHYTC6BXwe4LwZib/Yr/6ROv
            73nC/ecJK2w2n6PIWehs7qwigakzh1tf8iypj8kTl2taMMEgzO7bF9CgLQnm0eVj
            uPzvRRSsZ0dbBisKwkOTpt9aYG/WsuLZ7LmFKBvpVSvJJBYmgGmeqkx0Pijdg9PE
            kUP3Ek2tN5DoOFQzlPicujZ5p3akfTG4L2PNuZWf52zmY5sXmxEr0zoyeuXrIM42
            4c5qvh82yvP2M2AXty8s2O1jW11snemSLPVhxsnUlfMqic8rfO0QTPJg3WU/SmHp
            vmcyzUGpwYfm1wdOS2e9Ow5fSxR6TyHc14Lox4yXCLzGkPdBPcj8jG1qJ9Pqkwpa
            z9hGC3elTd3TDCocDRlrz6OQfE4j1OKCeaiuHCjZO3v3e0VxWh7T9Synez/thxi/
            UPKBL8Gh103AUCOQYGJkIdIKSyQusnfxCj93YE5cJUC9rPfrqe1Rjct3nGNj5E5w
            nVwU4HtvosPw6mGtPuUNA3fhvntZN+P+1hi9+322s1s0ttdBYjIYNKVRqiuGB8NH
            4xX8R6husmmRbOI1OFdtaruc30rSo1Y3/iYWdWaA1zokkYOztcjbffoznZlIBawm
            if4oKw==
            -----END CERTIFICATE-----


            *******************************************
            *******************************************""";

    @Test
    public void testCertificateParse() {
        List<KeystoreCertificate> certs = KeystoreResponseUtil.getAllKeystoreCertificates(RESPONSE);
        Assertions.assertEquals(3, certs.size());
    }

    @Test
    public void testCertificateParseWithChain() {
        List<KeystoreCertificate> certs = KeystoreResponseUtil.getAllKeystoreCertificates(RESPONSE_WITH_CHAIN);
        Assertions.assertEquals(2, certs.size());
    }
}
