package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UmezawasJitte = card("Umezawa's Jitte") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Whenever equipped creature deals combat damage, put two charge counters on Umezawa's Jitte.\n" +
        "Remove a charge counter from Umezawa's Jitte: Choose one —\n" +
        "• Equipped creature gets +2/+2 until end of turn.\n" +
        "• Target creature gets -1/-1 until end of turn.\n" +
        "• You gain 2 life.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage()
        effect = Effects.AddCounters(CounterType.CHARGE, 2, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE)
        effect = ModalEffect.chooseOne(
            Mode.noTarget(
                Effects.ModifyStats(2, 2, EffectTarget.EquippedCreature),
                "Equipped creature gets +2/+2 until end of turn"
            ),
            mode("Target creature gets -1/-1 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(-1, -1, creature)
            },
            Mode.noTarget(Effects.GainLife(2), "You gain 2 life"),
            countsAsModalSpell = false
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b6e5956-f795-451b-bb24-56462d1ced27.jpg?1783944176"
        ruling("2005-02-01", "If the Jitte is moved after the \"+2/+2\" mode is announced but before it resolves, the bonus is given to the creature that is equipped when the ability resolves.")
        ruling("2005-02-01", "The ability can be used any time Umezawa's Jitte's controller has priority — only the \"target creature\" choice has additional requirements. Choosing the \"Equipped creature gets +2/+2 until end of turn\" mode does nothing if the Jitte isn't equipped to a creature when the ability resolves.")
        ruling("2005-02-01", "If the \"target creature gets -1/-1 until end of turn\" mode is chosen, the target creature must also be announced.")
        ruling("2005-02-01", "Umezawa's Jitte's activated ability generates a modal choice. The choice is made when the ability is activated.")
        ruling("2005-02-01", "If the Jitte leaves the battlefield after the \"+2/+2\" mode is announced but before it resolves, the bonus is given to the creature that was most recently equipped once the ability resolves.")
    }
}
