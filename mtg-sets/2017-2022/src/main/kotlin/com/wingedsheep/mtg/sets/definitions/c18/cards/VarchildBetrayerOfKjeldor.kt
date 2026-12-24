package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VarchildBetrayerOfKjeldor = card("Varchild, Betrayer of Kjeldor") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Whenever Varchild deals combat damage to a player, that player creates that many 1/1 red Survivor " +
        "creature tokens.\n" +
        "Survivors your opponents control can't block, and they can't attack you or planeswalkers you " +
        "control.\n" +
        "When Varchild leaves the battlefield, gain control of all Survivors."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Survivor"),
            count = DynamicAmounts.triggerDamageAmount(),
            controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            imageUri = "https://cards.scryfall.io/normal/front/f/4/f4478979-19b6-4524-bbbd-519594c38f5a.jpg?1783934354",
        )
    }

    val survivors = GameObjectFilter.Permanent.withSubtype("Survivor")
    val opposing = GroupFilter(survivors.opponentControls())

    staticAbility {
        ability = CantBlock(opposing)
    }

    staticAbility {
        ability = CantAttackYou(opposing, coversPlaneswalkers = true)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(GroupFilter(survivors), Effects.GainControl(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/7849b360-afad-4f50-b455-3d118f7bfcd0.jpg?1783934335"
        ruling("2018-07-13", "Survivor is a creature type. Varchild's second ability affects any creatures your opponents control that happen to be Survivors, not just the Survivor tokens it creates. Similarly, its third ability affects all creatures that happen to be Survivors. A creature that's all creature types is a Survivor.")
        ruling("2018-07-13", "Varchild's second ability isn't locked in as Survivor tokens are created. For example, if a player gains control of Varchild, that player's Survivor tokens may attack Varchild's former controller.")
        ruling("2018-07-13", "The player who creates the Survivor tokens owns them, not Varchild's controller.")
    }
}
