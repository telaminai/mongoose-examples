/*
 * SPDX-FileCopyrightText: © 2024 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package com.telamin.mongoose.example.pnl.refdata;

public record Symbol(String symbolName, Instrument dealtInstrument, Instrument contraInstrument) {
}
