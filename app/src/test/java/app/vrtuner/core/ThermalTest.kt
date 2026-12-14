package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThermalTest {
    private val dump = """
        Thermal Status: 0
        Cached temperatures:
        	Temperature{mValue=55.468002, mType=3, mName=soc-usr, mStatus=0}
        HAL Ready: true
        Current temperatures from HAL:
        	Temperature{mValue=62.552002, mType=1, mName=gpuss-0, mStatus=0}
        	Temperature{mValue=67.884, mType=3, mName=soc-usr, mStatus=0}
        Current cooling devices from HAL:
    """.trimIndent()

    @Test fun readsLiveHalValueNotStaleCache() = assertEquals(67.884f, Thermal.socFromDumpsys(dump)!!, 0.001f)

    @Test fun missingSectionGivesNull() = assertNull(Thermal.socFromDumpsys("Cached temperatures:\n\tTemperature{mValue=55.4, mType=3, mName=soc-usr, mStatus=0}"))

    // Quest 2: no soc-usr; the hottest CPU/GPU sensor is used.
    @Test fun quest2UsesHottestCpuOrGpuSensor() = assertEquals(44.208f, Thermal.socFromDumpsys("""
        Current temperatures from HAL:
        	Temperature{mValue=29.9, mType=2, mName=batt-usr, mStatus=0}
        	Temperature{mValue=43.872, mType=1, mName=gpuss-0-usr, mStatus=0}
        	Temperature{mValue=44.208004, mType=1, mName=gpuss-1-usr, mStatus=0}
        	Temperature{mValue=43.1, mType=0, mName=cpuss-0-usr, mStatus=0}
        Current cooling devices from HAL:
    """.trimIndent())!!, 0.001f)
}
