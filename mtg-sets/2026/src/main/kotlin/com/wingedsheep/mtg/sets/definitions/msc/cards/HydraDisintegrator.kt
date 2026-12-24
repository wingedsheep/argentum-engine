package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats

val HydraDisintegrator = card("HYDRA Disintegrator") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a 2/1 black Villain creature token with menace, then attach " +
        "this Equipment to it. (A creature with menace can't be blocked except by two or more creatures.)\n" +
        "Equipped creature gets +3/+3.\n" +
        "Equip {4} ({4}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Villain"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/c/d/cd76092f-0f5e-4890-996c-33f4f47c659c.jpg?1783902796"
        ) then Effects.AttachEquipment(CollectionSlot.CreatedTokens.asTarget)
    }

    staticAbility {
        ability = ModifyStats(3, 3, Filters.EquippedCreature)
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "660"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/932cb77d-3d01-4212-b6ab-bbe66acd2563.jpg?1783903060"
    }
}
