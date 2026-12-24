package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RobeOfStars = card("Robe of Stars") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +0/+3.\n" +
        "Astral Projection — {1}{W}: Equipped creature phases out. (Treat it and anything attached to it " +
        "as though they don't exist until its controller's next turn.)\n" +
        "Equip {1}"

    staticAbility {
        ability = ModifyStats(0, 3)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.PhaseOut(EffectTarget.EquippedCreature)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Olena Richards"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2992175-5499-4a83-9ff2-03c7c34819c3.jpg?1783926256"
        ruling("2021-07-23", "Phasing out doesn't cause any “leaves the battlefield” abilities to trigger. Similarly, phasing in won't cause any “enters the battlefield” abilities to trigger.")
        ruling("2021-07-23", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2021-07-23", "Notably, this means you cannot equip Robe of Stars to another creature while it is phased out. If you activate the Astral Projection ability of an attached Robe of Stars in response to the equip ability, Robe of Stars will be phased out before the equip ability resolves and will not be moved.")
        ruling("2021-07-23", "An attacking or blocking creature that phases out is removed from combat.")
        ruling("2021-07-23", "Permanents phase back in during their controller's untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack and pay a cost of {T} during that turn. If a permanent had counters on it when it phased out, it will have those counters when it phases back in.")
        ruling("2021-07-23", "Phased out permanents are treated as though they don't exist. They can't be the target of spells or abilities, their static abilities have no effect on the game, their triggered abilities can't trigger, they can't attack or block, and so on.")
        ruling("2021-07-23", "Any continuous effects with a “for as long as” duration, such as that of Mind Flayer, ignore phased-out objects. If ignoring those objects causes the effect's conditions to no longer be met, the duration will expire.")
        ruling("2021-07-23", "As a creature is phased out, Auras and Equipment attached to it (including Robe of Stars) also phase out at the same time. Those Auras and Equipment will phase in attached to the creature they were attached to when they phased out.")
        ruling("2021-07-23", "If an opponent gains control of one of your creatures, that creature phases out, and the duration of the control-change effect expires before it phases back in, that creature phases in under your control as that opponent's next untap step begins. If they leave the game before their next untap step, it phases in as the next untap step begins after their turn would have begun.")
    }
}
