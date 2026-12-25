package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.ReduceEquipCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ArmMountedAnchor = card("Arm-Mounted Anchor") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has menace.\n" +
        "Whenever equipped creature deals combat damage to a player, draw two cards. Then discard two " +
        "cards unless you discard a Pirate card.\n" +
        "Equip {2}. This ability costs {2} less to activate if you have one or fewer cards in hand."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(2) then Effects.DiscardUnlessMatching(2, GameObjectFilter.Any.withSubtype("Pirate"))
    }

    equipAbility("{2}")

    staticAbility {
        ability = ReduceEquipCost(amount = 2, onlyOwnEquip = true)
        condition = Conditions.CardsInHandAtMost(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c617acc6-5dd6-4781-99fc-768e1d08c219.jpg?1783913914"
        ruling("2023-11-10", "You can discard either one Pirate card or two cards which may or may not be Pirates. If you really want to, you can discard two Pirate cards. (Admiral Brass will remember this.)")
    }
}
