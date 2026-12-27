package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player

val HymnOfTheWilds = card("Hymn of the Wilds") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "The first creature spell you cast each turn costs {1} less to cast.\n" +
        "You can't cast instant or sorcery spells."

    conspiracy = Conspiracy()

    staticAbility {
        activeZones = setOf(Zone.COMMAND)
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
            modification = CostModification.ReduceGeneric(1),
            gating = CostGating.NthOfTypePerTurn(1)
        )
    }

    staticAbility {
        activeZones = setOf(Zone.COMMAND)
        ability = PlayersCantCastSpells(affected = Player.You, spellFilter = GameObjectFilter.InstantOrSorcery)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Jason Rainville"
        flavorText = "Many attempt to speak with nature. Selvala speaks less, and nature answers more."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7902666-21f2-4590-9dca-e95858dbde70.jpg?1783937368"
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "If there are additional costs to cast a spell, or if the cost to cast a spell is increased by an effect, apply those increases before applying cost reductions.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "The first creature spell you cast each turn doesn't necessarily have to be the first spell you cast. For example, you could cast an artifact spell and then cast a creature spell that would get the discount.")
        ruling("2016-08-23", "If the first creature spell you cast in a turn has {X} in its mana cost, you choose the value of X before calculating the spell's total cost. For example, if the first creature spell you cast in a turn has a mana cost of {X}{G}, you could choose 1 as the value of X and pay {G} to cast the spell.")
        ruling("2016-08-23", "The first ability doesn't change the mana cost or mana value of any creature spell. It changes only the total cost you actually pay.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "If you have more than one Hymn of the Wilds in the command zone, their abilities will each apply to the first creature spell you cast each turn. For example, if you have two, the first creature spell you cast each turn costs {2} less to cast. Subsequent creature spells won't get a discount.")
        ruling("2016-08-23", "The ability can't affect the amount of colored mana you pay for a spell. It reduces only the generic component of that mana cost.")
        ruling("2016-08-23", "The cost reduction can apply to an alternative cost, such as a madness cost.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
    }
}
