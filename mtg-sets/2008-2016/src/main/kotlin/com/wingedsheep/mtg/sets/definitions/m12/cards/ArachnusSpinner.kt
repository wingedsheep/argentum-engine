package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Arachnus Spinner — Magic 2012 #162
 * {5}{G} · Creature — Spider · 5/7
 *
 * Reach
 * Tap an untapped Spider you control: Search your graveyard and/or library for a card named
 * Arachnus Web and put it onto the battlefield attached to target creature. If you search your
 * library this way, shuffle.
 *
 * - The cost is "tap an untapped Spider you control" ([Costs.TapPermanents]), not {T}: any Spider
 *   pays it, the Spinner itself included, summoning-sick or not (CR 302.6 applies only to {T}/{Q}).
 * - "And/or" is a zone choice made on resolution (Boonweaver Giant's shape). At least one zone is
 *   searched; the only choice with a rules consequence is whether the library is among them (it
 *   alone shuffles and counts as a library search, CR 701.23), so the options are "graveyard and
 *   library" and "graveyard". Every Web reachable from the library alone is in the first pool.
 * - The Web enters attached to the targeted creature through the move's host (Bitterheart Witch's
 *   shape). It isn't cast, so it doesn't target; the pool is `couldAttachTo(creature)`, so a Web that
 *   couldn't legally enchant that creature (protection from green) isn't offered. A hidden zone is in
 *   each pool, so the pick is up to one (failing to find, CR 701.23b).
 */
val ArachnusSpinner = card("Arachnus Spinner") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 5
    toughness = 7
    oracleText = "Reach\nTap an untapped Spider you control: Search your graveyard and/or library for a card " +
        "named Arachnus Web and put it onto the battlefield attached to target creature. If you search your " +
        "library this way, shuffle."

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Creature.withSubtype("Spider"))
        val creature = target(TargetFilter.Creature)
        val web = GameObjectFilter.Any.named("Arachnus Web").couldAttachTo(creature)
        val prompt = "Choose an Arachnus Web to put onto the battlefield attached to the target creature"
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice(
                    "Search your graveyard and library",
                    Effects.Pipeline {
                        val webs = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.GRAVEYARD, Zone.LIBRARY),
                                player = Player.You,
                                filter = web,
                            ),
                            search = true,
                        )
                        val chosen = chooseUpTo(1, from = webs, prompt = prompt)
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = creature)
                        run(Effects.ShuffleLibrary())
                        // CR 701.23 — the library was searched whether or not a Web was found.
                        run(EmitLibrarySearchedEventEffect)
                    }
                ),
                EffectChoice(
                    "Search your graveyard",
                    Effects.Pipeline {
                        val webs = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.GRAVEYARD),
                                player = Player.You,
                                filter = web,
                            )
                        )
                        val chosen = chooseUpTo(1, from = webs, prompt = prompt)
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = creature)
                    }
                ),
            )
        )
        description = "Tap an untapped Spider you control: Search your graveyard and/or library for a card " +
            "named Arachnus Web and put it onto the battlefield attached to target creature. If you search " +
            "your library this way, shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23321b80-d7e7-48fd-985d-1e9dc3adcd35.jpg?1783941063"
        ruling(
            "2017-03-14",
            "You can tap any untapped Spider you control, including one you haven't controlled continuously since " +
                "the beginning of your most recent turn, to pay the cost of Arachnus Spinner's activated ability. " +
                "You can even tap Arachnus Spinner itself to pay this cost."
        )
        ruling(
            "2017-03-14",
            "If you choose to search your library this way, you don't have to find a card named Arachnus Web, even " +
                "if one is there. You'll still shuffle your library after searching it."
        )
        ruling(
            "2017-03-14",
            "You may search both your graveyard and your library, but you can find a maximum of one card named " +
                "Arachnus Web."
        )
    }
}
