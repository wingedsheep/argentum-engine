package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoggSalvage = card("Mogg Salvage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "If an opponent controls an Island and you control a Mountain, you may cast this spell without " +
        "paying its mana cost.\n" +
        "Destroy target artifact."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Island")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Mountain"))
        )
    )

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Paolo Parente"
        flavorText = "Three moggs, one treasure, too bad."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/403aa48c-b684-4c54-8863-460958055a1f.jpg?1783945818"
        ruling("2021-06-18", "To cast Mogg Salvage without paying its mana cost, any opponent may control an Island, not just the one who controls the target artifact.")
        ruling("2021-06-18", "Who controls what lands is important only as you cast Mogg Salvage. Once it has been cast, you no longer controlling a Mountain or each opponent no longer controlling any Islands won't affect Mogg Salvage.")
        ruling("2021-06-18", "Casting a spell without paying its mana cost has no effect on its mana value. Mogg Salvage's mana value is always 3.")
        ruling("2021-06-18", "You don't sacrifice Nevinyrral's Disk to activate its ability. It's destroyed as part of the ability's resolution if it's still on the battlefield. If an effect gives Nevinyrral's Disk indestructible or regenerates it, it stays on the battlefield.")
    }
}
