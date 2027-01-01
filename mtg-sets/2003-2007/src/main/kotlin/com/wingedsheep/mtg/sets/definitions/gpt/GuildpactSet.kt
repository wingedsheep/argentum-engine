package com.wingedsheep.mtg.sets.definitions.gpt

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Guildpact (2006)
 *
 * Set Code: GPT
 * Release Date: February 3, 2006
 */
object GuildpactSet : MtgSet {

    override val code = "GPT"
    override val displayName = "Guildpact"
    override val releaseDate = "2006-02-03"
    override val block = "Ravnica"
    override val basicLandsFallbackCode = "RAV"

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    // Guildpact predates booster tokens. Keep the matching token printings here so
    // other printings of these spells can still use their own set's token art.
    override val tokenArt = listOf(
        TokenPrinting("Bat", "https://cards.scryfall.io/normal/front/0/0/00841e4b-0995-4fb5-93d6-e177beba4934.jpg"),
        TokenPrinting("Pegasus", "https://cards.scryfall.io/normal/front/1/e/1e77b5dd-af53-4229-bd7f-9b961ebde8f7.jpg"),
        TokenPrinting("Sand", "/images/tokens/gpt-sand.svg"),
        TokenPrinting("Saproling", "/images/tokens/rav-saproling.jpeg"),
        TokenPrinting("Spirit", "https://cards.scryfall.io/normal/front/0/6/06a96ac2-94a4-4b1c-a3c5-add1a3112cb2.jpg"),
        TokenPrinting("Weird", "/images/tokens/gpt-weird.svg"),
        TokenPrinting("Wurm", "https://cards.scryfall.io/normal/front/8/4/84dc847c-7a37-4c7f-b02c-30b3e4c91fb6.jpg"),
    )

    /**
     * 11 commons, 3 uncommons and a rare. Figures from mtg.wtf/pack/gpt, which doesn't balance Guildpact's commons,
     * many of them gold or hybrid, by color.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.gpt.cards"
}
