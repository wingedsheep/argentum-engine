package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EndlessRanksOfHydra = card("Endless Ranks of HYDRA") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "For each opponent, you create a 2/1 black Villain creature token with menace.\n" +
        "Whenever your commander enters or attacks, you may pay {1}{B}. If you do, return this card from " +
        "your graveyard to your hand."

    spell {
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = DynamicAmounts.playerCount(),
            creatureTypes = setOf("Villain"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/c/d/cd76092f-0f5e-4890-996c-33f4f47c659c.jpg?1783902796"
        )
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Permanent.commander().ownedByYou()).enters(),
            Triggers.a(GameObjectFilter.Permanent.commander().ownedByYou()).attacks()
        )
        triggerZones = setOf(Zone.GRAVEYARD)
        effect = Effects.MayPay(ManaCost.parse("{1}{B}"), Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Bartek Fedyczak"
        flavorText = "\"It matters not how many times we are defeated. HYDRA is eternal.\"\n—Baron Strucker"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27da10b3-a131-4afc-ab84-5df93160d81f.jpg?1783903287"
    }
}
