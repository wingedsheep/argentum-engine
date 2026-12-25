package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BattleAtTheHelvault = card("Battle at the Helvault") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II — For each player, exile up to one target non-Saga, nonland permanent that player controls " +
        "until this Saga leaves the battlefield.\n" +
        "III — Create Avacyn, a legendary 8/8 white Angel creature token with flying, vigilance, and " +
        "indestructible."

    sagaChapter(1) {
        target = TargetObject(
            filter = TargetFilter.NonlandPermanent.notSubtype(Subtype.SAGA),
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.MoveUntilSourceLeaves(EffectTarget.ContextTarget(0), Zone.EXILE))
    }

    sagaChapter(2) {
        target = TargetObject(
            filter = TargetFilter.NonlandPermanent.notSubtype(Subtype.SAGA),
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.MoveUntilSourceLeaves(EffectTarget.ContextTarget(0), Zone.EXILE))
    }

    sagaChapter(3) {
        effect = Effects.CreateToken(
                power = 8, toughness = 8, count = 1,
                creatureTypes = setOf("Angel"),
                colors = setOf(Color.WHITE),
                keywords = setOf(Keyword.FLYING, Keyword.VIGILANCE, Keyword.INDESTRUCTIBLE),
                name = "Avacyn", legendary = true,
            imageUri = "https://cards.scryfall.io/normal/front/2/c/2c8730fb-59ca-4cf7-96a4-d6ba3f6f2fbe.jpg?1783915237"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "719"
        artist = "Alix Branwyn"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0de0eaeb-9b62-427d-9873-d84de1740ddc.jpg?1783915486"
        ruling("2023-07-28", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2023-07-28", "Auras attached to the exiled permanents will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled permanents will cease to exist. When the cards return to the battlefield, they will be new objects with no connection to the cards that were exiled.")
        ruling("2023-07-28", "If Battle at the Helvault leaves the battlefield before its first or second chapter ability resolves, the target permanents won't be exiled.")
    }
}
