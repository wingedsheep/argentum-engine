package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPermanentOrPlayer

val Martyrdom = card("Martyrdom") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature you control gains \"{0}: The next 1 damage that would be dealt " +
        "to target creature, planeswalker, or player this turn is dealt to this creature instead.\" Only " +
        "you may activate this ability."

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantActivatedAbility(
            target = creature,
            restrictActivationTo = EffectTarget.Controller,
            ability = grantedActivatedAbility {
                cost = Costs.Free
                val recipient = target(TargetPermanentOrPlayer(permanentFilter = TargetFilter(GameObjectFilter.CreatureOrPlaneswalker)))
                effect = Effects.RedirectNextDamage(
                    protectedTargets = listOf(recipient),
                    redirectTo = EffectTarget.Self,
                    amount = 1
                )
                description = "{0}: The next 1 damage that would be dealt to target creature, planeswalker, " +
                    "or player this turn is dealt to this creature instead."
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10a"
        artist = "Mark Poole"
        flavorText = "\"Martyrs are cheaper than mercenaries, and a far better investment.\"\n—General Varchild"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ab5775a-7138-4526-83fe-350127695224.jpg?1783947201"
        ruling("2004-10-04", "If the target stops being a creature, you can’t redirect damage to it until/unless it becomes a creature again.")
        ruling("2004-10-04", "If the target creature is not still on the battlefield when the damage is to be redirected, the damage stays where it is.")
        ruling("2004-10-04", "Can be used to redirect damage from that creature to itself. This has no particularly useful effect.")
    }
}
