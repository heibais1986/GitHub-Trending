package com.example.githubtrending

import org.junit.runner.RunWith
import org.junit.runners.Suite

/**
 * 集成测试套件：运行所有端到端和集成测试
 * 验证需求: 1.1, 1.2, 1.3, 1.4, 2.1, 2.2, 2.3, 3.3, 3.4, 3.5, 3.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */
@RunWith(Suite::class)
@Suite.SuiteClasses(
    EndToEndFlowTest::class,
    DataFlowIntegrationTest::class,
    LinkConversionIntegrationTest::class,
    ErrorScenarioIntegrationTest::class,
    NetworkErrorSimulationTest::class
)
class IntegrationTestSuite {
    // 这个类用于组织和运行所有集成测试
    // 可以通过运行这个测试套件来执行所有的端到端测试
}