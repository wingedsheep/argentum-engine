package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HolyAvenger = card("Holy Avenger") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has double strike.\n" +
        "Whenever equipped creature deals combat damage, you may put an Aura card from your hand onto the " +
        "battlefield attached to it.\n" +
        "Equip {2}{W}"

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage()
        effect = Effects.Pipeline {
            val auras = gather(Zone.HAND, Player.You, GameObjectFilter.Enchantment.withSubtype("Aura").couldAttachTo(EffectTarget.DamageSource))
            val chosen = chooseUpTo(1, from = auras, prompt = "Put an Aura onto the battlefield attached to this creature")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = EffectTarget.DamageSource)
        }
    }

    equipAbility("{2}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Milivoj Ćeran"
        flavorText = "Divine light forged in steel."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d64d158-3477-4530-9596-2d4e4eceb11a.jpg?1783926258"
        ruling("2021-07-23", "You may put an Aura card onto the battlefield attached to the equipped creature if it could legally be attached to that creature.")
    }
}
