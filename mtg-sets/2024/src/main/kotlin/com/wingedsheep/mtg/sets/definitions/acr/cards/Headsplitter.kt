package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Headsplitter = card("Headsplitter") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a 1/1 black Assassin creature token with menace, then attach this Equipment to it.\n" +
        "Equipped creature gets +1/+0.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(1, 1, setOf(Color.BLACK), setOf("Assassin"), keywords = setOf(Keyword.MENACE)) then
            Effects.AttachEquipment(EffectTarget.PipelineTarget(CREATED_TOKENS, 0))
    }

    staticAbility {
        ability = ModifyStats(1, 0, Filters.EquippedCreature)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "289"
        artist = "L J Koh"
        flavorText = "Your own personal problem-solver."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59fcbf2a-46d5-4371-b4eb-a8dbebe18dcc.jpg?1783910894"
        ruling("2024-07-05", "The Assassin token that you create enters the battlefield as a 1/1 creature. Any abilities that trigger when a creature with a certain power enters the battlefield will see the token enter as a 1/1 creature. Static abilities that affect the Assassin's power and toughness may change this.")
        ruling("2024-07-05", "No player may take any actions between the time you create the Assassin token and the time Headsplitter becomes attached to it.")
        ruling("2024-07-05", "If the triggered ability causes two Assassins to be created (due to an effect such as that of Doubling Season), Headsplitter becomes attached to one of them.")
    }
}
