package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PlumesOfPeace = card("Plumes of Peace") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step.\n" +
        "Forecast — {W}{U}, Reveal this card from your hand: Tap target creature. (Activate only during your " +
        "upkeep and only once each turn.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    forecast("{W}{U}") {
        effect = Effects.Tap(target(TargetFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "124"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f02dcf40-03ad-463c-a14a-5dfc886dea4c.jpg?1783943397"
    }
}
