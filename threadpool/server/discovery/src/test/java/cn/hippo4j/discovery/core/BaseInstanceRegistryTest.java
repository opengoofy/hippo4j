/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.hippo4j.discovery.core;

import cn.hippo4j.common.model.InstanceInfo;
import org.junit.Assert;
import org.junit.Test;

public class BaseInstanceRegistryTest {

    private BaseInstanceRegistry registryWithClient(String callBackUrl) {
        BaseInstanceRegistry registry = new BaseInstanceRegistry();
        InstanceInfo instance = new InstanceInfo();
        instance.setAppName("example-item");
        instance.setInstanceId("192.168.1.10:8080_client");
        instance.setCallBackUrl(callBackUrl);
        registry.register(instance);
        return registry;
    }

    @Test
    public void registeredClientAddressIsAccepted() {
        BaseInstanceRegistry registry = registryWithClient("192.168.1.10:8080");
        Assert.assertTrue(registry.isRegisteredClientAddress("192.168.1.10:8080"));
        Assert.assertTrue(registry.isRegisteredClientAddress("192.168.1.10:8080/"));
    }

    @Test
    public void registeredClientAddressWithContextPathIsAccepted() {
        BaseInstanceRegistry registry = registryWithClient("192.168.1.10:8080/app");
        Assert.assertTrue(registry.isRegisteredClientAddress("192.168.1.10:8080/app"));
    }

    @Test
    public void unregisteredAddressesAreRejected() {
        BaseInstanceRegistry registry = registryWithClient("192.168.1.10:8080");
        // Internal metadata service and other arbitrary destinations (SSRF).
        Assert.assertFalse(registry.isRegisteredClientAddress("169.254.169.254"));
        Assert.assertFalse(registry.isRegisteredClientAddress("127.0.0.1:8848"));
        // Same host, different port or path is not the registered client.
        Assert.assertFalse(registry.isRegisteredClientAddress("192.168.1.10:9999"));
        Assert.assertFalse(registry.isRegisteredClientAddress("192.168.1.10:8080/actuator/env"));
        Assert.assertFalse(registry.isRegisteredClientAddress("192.168.1.10:8080@169.254.169.254"));
        Assert.assertFalse(registry.isRegisteredClientAddress(null));
        Assert.assertFalse(registry.isRegisteredClientAddress(""));
    }

    @Test
    public void emptyRegistryRejectsEverything() {
        Assert.assertFalse(new BaseInstanceRegistry().isRegisteredClientAddress("192.168.1.10:8080"));
    }
}
