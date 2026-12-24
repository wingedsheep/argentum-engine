package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats

val MidnightAngelArmor = card("Midnight Angel Armor") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a 1/1 white Soldier creature token, then attach this Equipment " +
        "to it.\n" +
        "Equipped creature gets +3/+3 and has flying and vigilance.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/7/0/70205fb6-7722-4974-a8c6-8909dbb1c96d.jpg?1783902798"
        ) then Effects.AttachEquipment(CollectionSlot.CreatedTokens.asTarget)
    }

    staticAbility {
        ability = ModifyStats(3, 3, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, Filters.EquippedCreature)
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Mateus Manhanini"
        flavorText = "\"Let us act as dead women should.\"\n—Aneka, to Ayo"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b5b87ba-c6cc-4f25-a5c9-22464a41de65.jpg?1783903298"
    }
}
