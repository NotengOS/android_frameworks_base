/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.systemui.shared.clocks

import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import com.android.systemui.customization.R

enum class NTClockType(
    @StringRes val clockId: Int,
    @LayoutRes val viewId: Int,
) {
    GENERAL(R.string.clock_id_general, R.layout.clock_general),
    GRAPHIC(R.string.clock_id_graphic, R.layout.clock_graphic),
    LONDON_UG(R.string.clock_id_london_ug, R.layout.clock_london_ug),
    NDOT(R.string.clock_id_ndot, R.layout.clock_ndot),
    NTYPE(R.string.clock_id_ntype, R.layout.clock_ntype),
    LONDON_UG_16B(R.string.clock_id_london_ug_16b, R.layout.clock_london_ug_16b),
    NDOT_16B(R.string.clock_id_ndot_16b, R.layout.clock_ndot_16b),
    NTYPE_16B(R.string.clock_id_ntype, R.layout.clock_ntype_16b),
    OLD_QUICKLOOK(R.string.clock_id_old_quick_look, R.layout.clock_old_quick_look),
    SPACE_AGE(R.string.clock_id_space_age, R.layout.clock_space_age),
    POLYLINE(R.string.clock_id_polyline, R.layout.clock_polyline),
    NSEGMENTS(R.string.clock_id_nsegments, R.layout.clock_nsegments),
    GOOEY(R.string.clock_id_gooey, R.layout.clock_gooey),
    MICROGRAPHICS(R.string.clock_id_micrographics, R.layout.clock_micrographics),
}
