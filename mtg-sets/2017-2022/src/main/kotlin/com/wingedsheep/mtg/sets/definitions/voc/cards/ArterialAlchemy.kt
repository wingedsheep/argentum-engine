package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ArterialAlchemy = card("Arterial Alchemy") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create a Blood token for each opponent you have. (It's an artifact " +
        "with \"{1}, {T}, Discard a card, Sacrifice this token: Draw a card.\")\n" +
        "Blood tokens you control are Equipment in addition to their other types and have \"Equipped " +
        "creature gets +2/+0\" and equip {2}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateBlood(DynamicAmounts.playerCount())
    }

    val blood = GroupFilter(GameObjectFilter.Artifact.youControl().token().withSubtype("Blood"))

    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantAdditionalTypesToGroup(filter = blood, addSubtypes = listOf("Equipment")),
                GrantStaticAbility(
                    ability = GrantActivatedAbility(
                        ability = ActivatedAbility.equip(cost = ManaCost.parse("{2}")),
                        filter = GroupFilter.source()
                    ),
                    filter = blood
                ),
                GrantStaticAbility(
                    ability = ModifyStats(2, 0, GroupFilter.attachedCreature()),
                    filter = blood
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afe2dba0-55f4-460c-aa89-3921414e7ea1.jpg?1783925000"
        ruling("2021-11-19", "If a Blood token is somehow both a creature and an Equipment, it can't be attached to a creature.")
        ruling("2021-11-19", "If you control more than one Arterial Alchemy, creatures equipped with Blood Equipment will get +2/+0 for each Arterial Alchemy. The equip cost is still {2}.")
        ruling("2021-11-19", "Blood tokens stop being Equipment if Arterial Alchemy leaves the battlefield. If any of them are attached to creatures at that time, they become unattached.")
        ruling("2025-01-24", "You can't sacrifice a Blood token to pay multiple costs.")
        ruling("2025-01-24", "If an effect refers to a Blood token, it means any artifact token with the subtype Blood, even if it has gained other subtypes.")
        ruling("2025-01-24", "Some triggered abilities trigger \"whenever you sacrifice a Blood token.\" These abilities trigger regardless of why you sacrificed that Blood token.")
    }
}
