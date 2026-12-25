package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MBakuJabariChieftain = card("M'Baku, Jabari Chieftain") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Noble Warrior"
    power = 4
    toughness = 3
    oracleText = "At the beginning of your end step, if there is no monarch, target opponent becomes the monarch.\n" +
        "Whenever a creature attacks one of your opponents, if that player is the monarch, that creature " +
        "gets +1/+1 and gains trample until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.Any(Conditions.YouAreTheMonarch, Conditions.AnOpponentIsTheMonarch))
        val t = target(Targets.Opponent)
        effect = Effects.BecomeMonarch(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingAnOpponent()).attacks()
        interveningIf = PlayerHasDesignation(Player.DefendingPlayer, PlayerDesignation.MONARCH)
        effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity) then Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Lee Woo-chul"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e330643-5714-4724-a65c-0873ce9cc5a6.jpg?1796744751"
    }
}
