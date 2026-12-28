package com.wingedsheep.gameserver.config

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.wingedsheep.sdk.model.PrintingRef
import org.springframework.boot.jackson.JacksonMixin

/** The SDK is independent of Jackson. Name the printing fields for Spring's HTTP request mapper. */
@JacksonMixin(PrintingRef::class)
abstract class PrintingRefMixin @JsonCreator constructor(
    @JsonProperty("setCode") setCode: String,
    @JsonProperty("collectorNumber") collectorNumber: String,
)
