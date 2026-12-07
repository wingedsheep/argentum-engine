package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Necromancer's Covenant — Alara Reborn #82
 * {3}{W}{B}{B} · Enchantment · Rare
 *
 * When this enchantment enters, exile all creature cards from target player's graveyard, then
 * create a 2/2 black Zombie creature token for each card exiled this way.
 * Zombies you control have lifelink.
 *
 * The exile is Crypt Incursion's pipeline: the token count reads the cards that actually reached
 * exile (`moveTracked`), not the graveyard's creature count before the move. The lifelink is a
 * lord-style grant over every Zombie you control, not only the tokens it made (second ruling).
 */
val NecromancersCovenant = card("Necromancer's Covenant") {
    manaCost = "{3}{W}{B}{B}"
    colorIdentity = "BW"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, exile all creature cards from target player's graveyard, " +
        "then create a 2/2 black Zombie creature token for each card exiled this way.\n" +
        "Zombies you control have lifelink."

    // "When this enchantment enters, exile all creature cards from target player's graveyard, then
    // create a 2/2 black Zombie creature token for each card exiled this way."
    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val creatures = gather(
                CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer, filter = GameObjectFilter.Creature)
            )
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE, player.asPlayer))
            run(
                Effects.CreateToken(
                    count = DynamicAmounts.distinctEntitiesIn(exiled),
                    power = 2,
                    toughness = 2,
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Zombie"),
                    imageUri = "https://cards.scryfall.io/normal/front/f/7/f7a49477-b7b5-4f0e-885f-e1d2b580c52e.jpg?1789754539"
                )
            )
        }
    }

    // "Zombies you control have lifelink."
    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter.AllCreaturesYouControl.withSubtype("Zombie"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10e39147-6261-4e49-b6f2-28584582489f.jpg?1783942424"
        ruling("2009-05-01", "The Zombie tokens are put onto the battlefield under your control.")
        ruling(
            "2009-05-01",
            "Necromancer's Covenant grants lifelink to all Zombies you control, not just the tokens put " +
                "onto the battlefield with its first ability."
        )
    }
}
