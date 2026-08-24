package com.xius.librarybuilder.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.ParsedIntent;


@Component
public class IntentMergeService {

    private static final Logger log = LoggerFactory.getLogger(IntentMergeService.class);

    public ParsedIntent merge(ParsedIntent pre, ParsedIntent ai) {

        ParsedIntent result = (ai != null) ? ai : new ParsedIntent();

        if (pre == null) {
            return result;
        }

        if (pre.getNetworkId() != null) {
            result.setNetworkId(pre.getNetworkId());
        }

        if (pre.getValidity() != null) {
            result.setValidity(pre.getValidity());
        }

        if (pre.getCharge() != null) {
            result.setCharge(pre.getCharge());
        }

        if (pre.getRenewal() != null) {
            result.setRenewal(pre.getRenewal());
        }

        log.debug("Merged intent: networkId={}, charge={}, validity={}, renewal={} (pre-extracted fields retained)",
                result.getNetworkId(), result.getCharge(), result.getValidity(), result.getRenewal());

        return result;
    }
}
