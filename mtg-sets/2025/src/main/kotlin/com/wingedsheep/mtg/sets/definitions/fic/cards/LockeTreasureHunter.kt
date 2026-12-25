package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LockeTreasureHunter = card("Locke, Treasure Hunter") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 3
    oracleText = "Locke can't be blocked by creatures with greater power.\n" +
        "Mug — Whenever Locke attacks, each player mills a card. If a land card was milled this way, " +
        "create a Treasure token. Until end of turn, you may cast a spell from among those cards."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerGreaterThanEntity(EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val milled = collectFrom(Player.Each) { mill(1) }
            ifNotEmpty(milled, GameObjectFilter.Land) { run(Effects.CreateTreasure()) }
            run(Effects.GrantMayPlayFromExile(milled, nonLandOnly = true, maxPlays = 1))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "AKAGI"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42cd66f2-0704-4c8e-b5de-6df93f4a8bed.jpg?1783906344"
        ruling("2025-06-06", "If you cast a spell from among the milled cards using another permission, Locke's effect doesn't apply. You can cast another spell from among the milled cards using the permission granted by Locke's last ability.")
        ruling("2025-06-06", "As long as one or more lands were milled this way, you'll create a Treasure token. Additional land cards milled beyond the first won't cause you to create additional Treasures.")
        ruling("2025-06-06", "You must pay the costs to cast that spell. If it has an alternative cost, you may cast it for that cost instead.")
        ruling("2025-06-06", "Losing control of Locke after the last ability has triggered won't affect your ability to cast a spell from among the milled cards.")
        ruling("2025-06-06", "Once Locke has been blocked, changing its power or the power of the blocking creature won't cause Locke to become unblocked.")
        ruling("2025-06-06", "You must follow the normal timing permissions and restrictions of the spell you cast from among those cards.")
    }
}
