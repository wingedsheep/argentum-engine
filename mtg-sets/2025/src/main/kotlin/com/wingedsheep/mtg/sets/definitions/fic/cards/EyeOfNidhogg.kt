package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val EyeOfNidhogg = card("Eye of Nidhogg") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature is a black Dragon with base power and toughness 4/2, has flying and " +
        "deathtouch, and is goaded. (It attacks each combat if able and attacks a player other than you if " +
        "able.)\n" +
        "When Eye of Nidhogg is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = TransformPermanent(
            setColors = setOf(Color.BLACK), setCreatureSubtypes = setOf("Dragon"),
            clearCreatureSubtypes = true
        )
    }

    staticAbility {
        ability = SetBasePowerToughnessStatic(4, 2)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = Goaded()
    }

    triggeredAbility {
        trigger = Triggers.self.leaves(to = Zone.GRAVEYARD)
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Erion Makuo"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/186862e7-91ba-47e9-bc38-e8e20772d40c.jpg?1783906359"
        ruling("2025-06-06", "Eye of Nidhogg may enchant a permanent that is only temporarily a creature, such as a Vehicle. If this happens, Eye of Nidhogg will be put into its owner's graveyard as a state-based action once the creature stops being a creature.")
        ruling("2025-06-06", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2025-06-06", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if Eye of Nidhogg becomes attached to it or unattached from it during that turn.")
        ruling("2025-06-06", "Eye of Nidhogg overwrites all colors and creature types the enchanted creature has. It's just a black Dragon. The creature keeps any supertypes it has (such as legendary), as well as any other card types it has (such as enchantment).")
        ruling("2025-06-06", "Effects that modify the creature's power and/or toughness without setting base power and/or toughness will apply to the creature no matter when they started to take effect. The same is true for counters that change its power and/or toughness and effects that switch its power and toughness.")
        ruling("2025-06-06", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2025-06-06", "Eye of Nidhogg overwrites all previous effects that set the creature's base power and toughness to specific values. Any power- or toughness-setting effects that start to apply afterward will overwrite this effect.")
        ruling("2025-06-06", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2025-06-06", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2025-06-06", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
    }
}
