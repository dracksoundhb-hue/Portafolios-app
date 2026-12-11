package com.portafolios.core.importer

import com.portafolios.core.calc.PortfolioCalculator
import com.portafolios.core.model.Transaction

/** Instruments of a file split by whether the position stays open once the file is imported. */
data class PositionStatus(val open: Set<String>, val closed: Set<String>)

object ImportSelection {
    /**
     * Net position per instrument after adding the file's new rows to what the portfolio already holds.
     * Rows already imported are skipped so they do not count twice. Movements without an instrument
     * (deposits, fees...) are in neither set.
     */
    fun positionStatus(preview: ImportPreview, existing: List<Transaction>): PositionStatus {
        val keys = preview.rows.mapNotNull { it.transaction.instrumentKey }.toSet()
        val positions = PortfolioCalculator.positions(existing + preview.newRows.map { it.transaction })
            .associateBy { it.symbol }
        val open = keys.filter { positions[it]?.isOpen == true }.toSet()
        return PositionStatus(open, keys - open)
    }
}
