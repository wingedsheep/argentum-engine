package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaskiaTheUnyielding = card("Saskia the Unyielding") {
    manaCost = "{B}{R}{G}{W}"
    colorIdentity = "WBRG"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 4
    oracleText = "Vigilance, haste\n" +
        "As Saskia enters, choose a player.\n" +
        "Whenever a creature you control deals combat damage to a player, it deals that much damage to the " +
        "chosen player."

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DealDamage(
            DynamicAmounts.triggerDamageAmount(),
            EffectTarget.PlayerRef(Player.ChosenPlayer),
            damageSource = EffectTarget.TriggeringEntity,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "41"
        artist = "Greg Opalinski"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b483db6-b614-4af1-820a-42a4ee0c8707.jpg?1783937083"
        ruling("2016-11-08", "The damage that Saskia's ability causes a creature to deal isn't combat damage.")
        ruling("2016-11-08", "If Saskia leaves the battlefield and returns, you choose a player again. It doesn't remember the previously chosen player.")
        ruling("2016-11-08", "If a creature you control deals combat damage to the chosen player, it deals that much damage to that player again.")
        ruling("2016-11-08", "Once the chosen player has left the game, Saskia's triggered ability will have no effect.")
    }
}
