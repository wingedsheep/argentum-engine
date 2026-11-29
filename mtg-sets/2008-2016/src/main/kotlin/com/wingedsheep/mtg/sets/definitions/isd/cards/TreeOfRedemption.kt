package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CreatureStat

/**
 * Tree of Redemption
 * {3}{G}
 * Creature — Plant
 * 0/13
 *
 * Defender
 * {T}: Exchange your life total with this creature's toughness.
 *
 * One [Effects.ExchangeLifeAndStat] with `stat = TOUGHNESS` and the life side on the controller
 * (CR 701.12g) — the green twin of Tree of Perdition. You receive the Tree's *projected*
 * toughness, while its base toughness is set at Layer 7b, so Auras/counters apply on top.
 */
val TreeOfRedemption = card("Tree of Redemption") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant"
    power = 0
    toughness = 13
    oracleText = "Defender\n" +
        "{T}: Exchange your life total with this creature's toughness."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ExchangeLifeAndStat(stat = CreatureStat.TOUGHNESS)
        description = "Exchange your life total with this creature's toughness"
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "207"
        artist = "Vincent Proce"
        flavorText = "The executioner's tree in Thraben Cathedral holds the power to absolve more than the souls of the hanged."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6110bba-5c2d-4183-9dd0-d85a4cc42753.jpg?1783940907"
        ruling(
            "2018-03-16",
            "When its activated ability resolves, Tree of Redemption's toughness will become your " +
                "former life total and you will gain or lose an amount of life necessary so that your " +
                "life total equals Tree of Redemption's former toughness. Other effects that interact " +
                "with life gain or life loss will interact with this effect accordingly."
        )
        ruling(
            "2018-03-16",
            "Any toughness-modifying effects, counters, Auras, or Equipment will apply after its " +
                "toughness is set to your former life total. For example, say Tree of Redemption is " +
                "enchanted with Lunarch Mantle (which makes it 2/15) and your life total is 7. After the " +
                "exchange, Tree of Redemption would be a 2/9 creature (its toughness became 7, which was " +
                "then modified by Lunarch Mantle) and your life total would be 15."
        )
        ruling(
            "2018-03-16",
            "If Tree of Redemption isn't on the battlefield when its activated ability resolves, the " +
                "exchange can't happen and the ability will have no effect."
        )
    }
}
