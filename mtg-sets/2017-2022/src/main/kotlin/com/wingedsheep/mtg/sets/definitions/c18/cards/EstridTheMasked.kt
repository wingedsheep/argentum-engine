package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EstridTheMasked = card("Estrid, the Masked") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Planeswalker — Estrid"
    oracleText = "+2: Untap each enchanted permanent you control.\n" +
        "−1: Create a white Aura enchantment token named Mask attached to another target permanent. The " +
        "token has enchant permanent and umbra armor.\n" +
        "−7: Mill seven cards. Return all non-Aura enchantment cards from your graveyard to the " +
        "battlefield, then do the same for Aura cards.\n" +
        "Estrid, the Masked can be your commander."

    startingLoyalty = 3

    loyaltyAbility(+2) {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.enchanted().youControl()),
            Effects.Untap(EffectTarget.IterationEntity),
        )
    }

    loyaltyAbility(-1) {
        val t = target(TargetFilter.Permanent.other())
        effect = Effects.CreateAuraToken("Mask", t)
    }

    loyaltyAbility(-7) {
        effect = Effects.Pipeline {
            mill(7)
            val nonAuras = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Enchantment.notSubtype(Subtype("Aura")))
            move(nonAuras, CardDestination.ToZone(Zone.BATTLEFIELD))
            val auras = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Enchantment.withSubtype("Aura"))
            move(auras, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "40"
        artist = "Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/3340b83e-72dc-42e2-9f93-92f732c047df.jpg?1783934330"
        ruling("2018-07-13", "You choose what each returning Aura will enchant just before that Aura enters the battlefield. The chosen recipient must be able to legally be enchanted by the Aura. This doesn't target the player or permanent it will enchant, so an opponent's permanent with hexproof may be chosen this way.")
        ruling("2018-07-13", "If an Aura card can't enchant anything, it remains in your graveyard.")
        ruling("2018-07-13", "An enchanted permanent is one with an Aura attached to it. Enchantment permanents you control that don't have Auras attached to them aren't enchanted.")
        ruling("2018-07-13", "If an Aura with umbra armor is itself enchanted by another Aura with umbra armor, destroying either the first Aura or the permanent it enchants will result in only the second Aura being destroyed instead.")
        ruling("2018-07-13", "Estrid's second ability can't target Estrid, but the Mask token may legally enchant Estrid if you find a way to move it onto her.")
        ruling("2018-07-13", "Estrid's second ability might target a permanent that can't have the Aura token attached to it. In this case, the token isn't created at all.")
        ruling("2018-07-13", "All of the non-Aura enchantments put onto the battlefield with Estrid's third ability enter at the same time. If any have triggered abilities that trigger on something else entering the battlefield, they'll see each other.")
        ruling("2018-07-13", "Aura cards returned with Estrid's third ability may enchant non-Aura enchantments put onto the battlefield with that ability.")
        ruling("2024-06-07", "Umbra armor's effect is applied no matter why the enchanted creature would be destroyed: because it's been dealt lethal damage, or because it's being affected by an effect that says to \"destroy\" it (such as Breathe Your Last). In either case, all damage is removed from the creature and the Aura is destroyed instead.")
        ruling("2024-06-07", "Umbra armor's effect is not regeneration. Specifically, if umbra armor's effect is applied, the enchanted creature does not become tapped and is not removed from combat as a result. Effects that say the enchanted creature can't be regenerated won't prevent umbra armor's effect from being applied.")
        ruling("2024-06-07", "Umbra armor's effect is mandatory. If the enchanted creature would be destroyed, you must remove all damage from it (if it has any) and destroy the Aura that has umbra armor instead.")
        ruling("2024-06-07", "If a creature you control is enchanted with multiple Auras that have umbra armor, and the enchanted creature would be destroyed, one of those Auras is destroyed instead—but only one of them. You choose which one because you control the enchanted creature.")
        ruling("2024-06-07", "If a spell or ability would destroy both an Aura with umbra armor and the creature it's enchanting at the same time, umbra armor's effect will save the enchanted creature from being destroyed. Instead, the spell or ability will destroy the Aura in two different ways at the same time, but the result is the same as destroying it once.")
        ruling("2024-06-07", "Some printings of this card refer to the ability \"totem armor\". This ability's name has been replaced with \"umbra armor\". This change does not affect the gameplay function of this card.")
        ruling("2024-06-07", "Umbra armor has no effect if the enchanted creature is put into a graveyard for any other reason, such as if it's sacrificed, if the \"legend rule\" applies to it, or if its toughness is 0 or less.")
        ruling("2024-06-07", "If a creature enchanted with an Aura that has umbra armor has indestructible, lethal damage and effects that try to destroy it simply have no effect. Umbra armor won't do anything because it won't have to.")
        ruling("2024-06-07", "If a spell or ability says that it would \"destroy\" a creature enchanted with an Aura that has umbra armor, that spell or ability is what causes the Aura to be destroyed instead. Umbra armor doesn't destroy the Aura; rather, it changes the effects of the spell or ability. On the other hand, if a spell or ability deals lethal damage to a creature enchanted with an Aura that has umbra armor, the game rules regarding lethal damage cause the Aura to be destroyed, not that spell or ability.")
        ruling("2024-06-07", "If a creature enchanted with an Aura that has umbra armor would be destroyed by multiple state-based actions at the same time (most likely because a creature with deathtouch has dealt damage to that creature greater than or equal to its toughness), umbra armor's effect will replace all of them and save the creature.")
    }
}
