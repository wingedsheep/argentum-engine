package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JavelinOfLightning = card("Javelin of Lightning") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "Flash\n" +
        "When this Equipment enters, attach it to target creature you control.\n" +
        "During your turn, equipped creature gets +2/+0 and has first strike.\n" +
        "Equip {4} ({4}: Attach to target creature you control. Equip only as a sorcery.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EquippedCreature)
        condition = Conditions.IsYourTurn
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.EquippedCreature)
        condition = Conditions.IsYourTurn
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "185"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13d2f660-97f9-404b-82bb-37e396602580.jpg?1783922736"
        ruling("2022-06-10", "Javelin of Lightning doesn't enter the battlefield attached to a creature. Instead, the Equipment enters the battlefield and then a triggered ability attaches it to a creature. You may cast Javelin of Lightning even if you don't control any creatures.")
        ruling("2022-06-10", "Attaching an Equipment with its enters-the-battlefield triggered ability isn't the same as using its equip ability. You don't pay mana for the attachment, and the timing restrictions for equip abilities don't apply.")
        ruling("2022-06-10", "If the target creature becomes an illegal target, the Equipment remains on the battlefield unattached.")
    }
}
