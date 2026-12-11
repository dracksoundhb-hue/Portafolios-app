package com.portafolios.core

import com.portafolios.core.importer.ImportPreview
import com.portafolios.core.importer.ImportSelection
import com.portafolios.core.importer.ImportedRow
import com.portafolios.core.model.Broker
import com.portafolios.core.model.Transaction
import com.portafolios.core.model.TxType
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ImportSelectionTest {
    private val d = LocalDate.of(2024, 1, 1)
    private fun tx(type: TxType, sym: String?, q: String = "0", day: Long = 0, amount: String = "0") =
        Transaction(d.plusDays(day), type, sym, BigDecimal(q), BigDecimal("10"), amount = BigDecimal(amount))
    private fun preview(vararg rows: Pair<Transaction, Boolean>) =
        ImportPreview(Broker.OTHER, rows.mapIndexed { i, (t, dup) -> ImportedRow(t, "f$i", dup) }, emptyList(), 0)

    @Test fun splitsOpenAndClosed() {
        val p = preview(
            tx(TxType.BUY, "AAPL", "10") to false,
            tx(TxType.BUY, "MSFT", "5") to false, tx(TxType.SELL, "MSFT", "5", day = 1) to false,
            tx(TxType.DIVIDEND, "KO", amount = "3") to false,
            tx(TxType.DEPOSIT, null, amount = "100") to false,
        )
        val s = ImportSelection.positionStatus(p, emptyList())
        assertEquals(setOf("AAPL"), s.open)
        assertEquals(setOf("MSFT", "KO"), s.closed)
    }

    @Test fun usesPortfolioHoldingsAndSkipsDuplicates() {
        val existingBuy = tx(TxType.BUY, "AMD", "4")
        val p = preview(existingBuy to true, tx(TxType.SELL, "AMD", "4", day = 1) to false, tx(TxType.SELL, "NVDA", "2", day = 1) to false)
        val s = ImportSelection.positionStatus(p, listOf(existingBuy, tx(TxType.BUY, "NVDA", "5")))
        assertEquals(setOf("NVDA"), s.open)
        assertEquals(setOf("AMD"), s.closed)
    }
}
