package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bludgeon Brawl — New Phyrexia #80
 * {2}{R} · Enchantment
 *
 * Each noncreature, non-Equipment artifact is an Equipment with equip {X} and "Equipped creature
 * gets +X/+0," where X is that artifact's mana value.
 *
 * One printed ability whose single effect spans two layers, so it is one [CompositeStaticAbility]
 * and its affected set is locked when it first applies (CR 613.6):
 *  - Layer 4: [GrantAdditionalTypesToGroup] adds the Equipment subtype (the artifacts keep their
 *    other types and abilities).
 *  - Layer 6: two [GrantStaticAbility] grants hand each artifact "equip {X}" — a self-scoped
 *    [GrantActivatedAbility] whose cost is [AbilityCost.OwnManaValue] — and "Equipped creature gets
 *    +X/+0" — a [GrantDynamicStats] over the artifact's own mana value.
 *
 * The lock is what keeps the grants on an artifact that, once it is an Equipment, no longer reads
 * "non-Equipment". An artifact that later becomes a creature drops out of the set, stops being an
 * Equipment and is unattached by the state-based action for an Equipment that isn't one.
 */
val BludgeonBrawl = card("Bludgeon Brawl") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Each noncreature, non-Equipment artifact is an Equipment with equip {X} and " +
        "\"Equipped creature gets +X/+0,\" where X is that artifact's mana value."

    val brawlers = GroupFilter(GameObjectFilter.Artifact.notCreature().notSubtype(Subtype.EQUIPMENT))
    val ownManaValue = DynamicAmounts.manaValueOf(EffectTarget.Self)

    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantAdditionalTypesToGroup(filter = brawlers, addSubtypes = listOf("Equipment")),
                GrantStaticAbility(
                    ability = GrantActivatedAbility(
                        ability = ActivatedAbility.equip(AbilityCost.OwnManaValue),
                        filter = GroupFilter.source(),
                    ),
                    filter = brawlers,
                ),
                GrantStaticAbility(
                    ability = GrantDynamicStats(
                        filter = GroupFilter.attachedCreature(),
                        powerBonus = ownManaValue,
                        toughnessBonus = DynamicAmounts.fixed(0),
                    ),
                    filter = brawlers,
                ),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a30fa96d-64d1-423e-a62e-d43453ea838d.jpg?1783941309"
        ruling("2011-06-01", "The affected artifacts retain their other types and abilities.")
        ruling("2011-06-01", "An Equipment that's also a creature can't be equipped to anything.")
        ruling(
            "2011-06-01",
            "If an artifact affected by Bludgeon Brawl later becomes a creature, Bludgeon Brawl's effect " +
                "no longer applies to it. That artifact will stop being an Equipment and become unattached " +
                "from any creature it was attached to; it will remain on the battlefield. The same thing " +
                "if Bludgeon Brawl leaves the battlefield."
        )
        ruling(
            "2011-06-01",
            "While Bludgeon Brawl is on the battlefield, an Aura enchantment that somehow becomes an artifact " +
                "in addition to its other types will also become an Equipment. Any of its abilities that refer " +
                "to either \"enchanted creature\" or \"equipped creature\" refer to the creature it's currently " +
                "attached to. It can be attached to other creatures using its equip ability. If you try to attach " +
                "the Aura Equipment to a creature it can't legally be attached to, it remains where it is. If the " +
                "creature it's attached to becomes an illegal permanent for it to enchant, the Aura Equipment will " +
                "be put into its owner's graveyard as a state-based action."
        )
    }
}
