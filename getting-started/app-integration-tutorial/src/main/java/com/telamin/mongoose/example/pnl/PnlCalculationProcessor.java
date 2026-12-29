package com.telamin.mongoose.example.pnl;

import com.telamin.fluxtion.builder.DataFlowBuilder;
import com.telamin.fluxtion.runtime.DataFlow;
import com.telamin.mongoose.example.pnl.calculator.PnlSummaryCalc;
import com.telamin.mongoose.example.pnl.calculator.TradeFilter;
import com.telamin.mongoose.example.pnl.calculator.TradeLegToPositionAggregate;
import com.telamin.mongoose.example.pnl.events.Trade;
import com.telamin.mongoose.example.pnl.events.TradeLeg;
import lombok.Getter;
import lombok.Setter;

import java.util.function.Supplier;

import static com.telamin.mongoose.example.pnl.server.PnlExampleMain.EOB_TRADE_KEY;

public class PnlCalculationProcessor implements Supplier<DataFlow> {

    @Getter
    @Setter
    private String sinkId = "pnl-sink";

    @Getter @Setter
    private String pointerFileName = "./data-in/tradesIn.readPointer";

    @Override
    public DataFlow get() {
        PnlSummaryCalc pnlSummaryCalc = new PnlSummaryCalc();
        TradeFilter tradeFilter = new TradeFilter();
        tradeFilter.setPointerFileName(pointerFileName);

        DataFlow processor = DataFlowBuilder.subscribe(Trade.class)
                .flatMapFromArray(Trade::tradeLegs, EOB_TRADE_KEY)
                .groupBy(TradeLeg::instrument, TradeLegToPositionAggregate::new)
                .publishTriggerOverride(pnlSummaryCalc)
                .map(pnlSummaryCalc::calcMtmAndUpdateSummary)
                .filter(tradeFilter::publishPnlResult)
                .sink(sinkId)
                .build();

        return processor;
    }
}
