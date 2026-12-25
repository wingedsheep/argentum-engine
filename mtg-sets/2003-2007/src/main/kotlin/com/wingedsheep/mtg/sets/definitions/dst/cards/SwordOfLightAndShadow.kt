package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SwordOfLightAndShadow = card("Sword of Light and Shadow") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from white and from black.\n" +
        "Whenever equipped creature deals combat damage to a player, you gain 3 life and you may return up " +
        "to one target creature card from your graveyard to your hand.\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.WHITE, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.BLACK, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.CreatureInYourGraveyard, optional = true)
        effect = Effects.GainLife(3) then Effects.May(Effects.ReturnToHandFromGraveyard(t))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61d08a91-665e-458c-9b8f-4ebd5f54a0d6.jpg?1783944416"
        ruling("2020-08-07", "The triggered ability can target a creature card that was put into your graveyard as a result of state-based actions immediately after the combat damage that caused the ability to trigger.")
        ruling("2020-08-07", "If you choose a target creature card in your graveyard and that card is an illegal target by the time the triggered ability tries to resolve, the ability won't resolve. You won't gain 3 life. If you don't choose a target at all, you just gain 3 life.")
    }
}
