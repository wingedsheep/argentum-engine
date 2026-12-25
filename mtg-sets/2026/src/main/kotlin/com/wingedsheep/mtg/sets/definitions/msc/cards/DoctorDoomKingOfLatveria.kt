package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoctorDoomKingOfLatveria = card("Doctor Doom, King of Latveria") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Noble Villain"
    power = 3
    toughness = 3
    oracleText = "Whenever you discard one or more land cards, each opponent loses 2 life.\n" +
        "At the beginning of combat on your turn, target Villain you control gains menace until end of " +
        "turn. It connives. (Draw a card, then discard a card. If you discarded a nonland card, put a " +
        "+1/+1 counter on that creature.)"

    triggeredAbility {
        trigger = Triggers.you.discards(GameObjectFilter.Land, batch = true)
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Villain").youControl()))
        effect = Effects.GrantKeyword(Keyword.MENACE, t) then Effects.Connive(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Nathaniel Himawan"
        flavorText = "\"Kneel before Doom.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/099ed408-9178-4403-8b2d-479ca3cbda9b.jpg?1783903303"
    }
}
