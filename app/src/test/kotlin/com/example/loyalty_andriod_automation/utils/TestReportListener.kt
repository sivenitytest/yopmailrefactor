package com.example.loyalty_andriod_automation.utils

import org.testng.ITestContext
import org.testng.ITestListener
import org.testng.ITestResult

class TestReportListener : ITestListener {

    private val results = mutableListOf<TestResultSummary>()

    data class TestResultSummary(
        val name: String,
        val description: String,
        val status: String,
        val error: String
    )

    override fun onTestSuccess(result: ITestResult) {
        addResult(result, "PASSED")
    }

    override fun onTestFailure(result: ITestResult) {
        addResult(result, "FAILED")
    }

    override fun onTestSkipped(result: ITestResult) {
        addResult(result, "SKIPPED")
    }

    private fun addResult(result: ITestResult, status: String) {
        val description = result.method.description ?: "No description provided"
        val error = result.throwable?.let { 
            "${it.javaClass.simpleName}: ${it.message?.take(100)}..." 
        } ?: "-"
        
        results.add(TestResultSummary(result.name, description, status, error))
    }

    override fun onFinish(context: ITestContext) {
        println("\n" + "=".repeat(100))
        println("TEST EXECUTION SUMMARY TABLE")
        println("-".repeat(100))
        printf("%-30s | %-30s | %-10s | %-20s\n", "Test Case Name", "Description", "Status", "Comments/Error")
        println("-".repeat(100))
        
        results.forEach {
            printf("%-30s | %-30s | %-10s | %-20s\n", 
                it.name.take(30), 
                it.description.take(30), 
                it.status, 
                it.error.take(20)
            )
        }
        println("=".repeat(100) + "\n")
    }

    private fun printf(format: String, vararg args: Any?) {
        System.out.format(format, *args)
    }
}
