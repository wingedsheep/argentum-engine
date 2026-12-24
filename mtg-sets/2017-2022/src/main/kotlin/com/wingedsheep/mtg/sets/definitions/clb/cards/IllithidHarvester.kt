package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val IllithidHarvester = card("Illithid Harvester") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "Ceremorphosis — When this creature enters, turn any number of target tapped nontoken creatures " +
        "face down. They're 2/2 Horror creatures."

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.nontoken().tapped()), unlimited = true)
        effect = Effects.ForEachTarget(Effects.TurnFaceDown(EffectTarget.ContextTarget(0)) then Effects.GrantStaticAbility(GrantSubtype("Horror", GroupFilter.source()), EffectTarget.ContextTarget(0), Duration.Permanent))
    }

    adventure("Plant Tadpoles") {
        manaCost = "{X}{U}{U}"
        typeLine = "Sorcery — Adventure"
        oracleText = "Tap X target creatures. They don't untap during their controllers' next untap steps. (Then exile this card. You may cast the creature later from exile.)"
        spell {
            target = TargetObject(filter = TargetFilter.Creature, unlimited = true, dynamicMinCount = DynamicAmounts.xValue(), dynamicMaxCount = DynamicAmounts.xValue())
            effect = Effects.ForEachTarget(Effects.Tap(EffectTarget.ContextTarget(0)) then Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, EffectTarget.ContextTarget(0), Duration.UntilAfterAffectedControllersNextUntap()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "David Astruga"
        flavorText = "\"Your mind belongs to the Emperor now.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df9573a3-d013-4631-98ed-78418bf0bc78.jpg?1783922787"
        ruling("2022-06-10", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it’s a token) or cease to be a copy (if it’s a nontoken permanent), and so you won’t be able to cast it as an Adventure.")
        ruling("2022-06-10", "Players may look at face-down permanents they control at any time.")
        ruling("2022-06-10", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card’s normal characteristics. The spell’s color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2022-06-10", "An adventurer card is a permanent card in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it’s in your graveyard, Altar of Bhaal is an artifact card whose mana value is 2.")
        ruling("2022-06-10", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won’t give you permission to cast it as a permanent spell.")
        ruling("2022-06-10", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it’s not possible to cast the copy from exile.")
        ruling("2022-06-10", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it’s legal to cast that spell.")
        ruling("2022-06-10", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner’s graveyard as it resolves. For as long as it remains exiled, that player may cast it as a permanent spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won’t be exiled and the spell’s controller won’t be able to cast it as a permanent later.")
        ruling("2022-06-10", "You must still follow any relevant timing rules for the permanent spell you cast from exile. Normally, you’ll be able to cast it only during your main phase while the stack is empty.")
        ruling("2022-06-10", "If a face-down permanent leaves the battlefield, its owner must reveal it to all players.")
        ruling("2022-06-10", "Illithid Harvester's triggered ability can't turn double-faced cards face down.")
        ruling("2022-06-10", "The Commander Legends: Battle for Baldur's Gate set includes no way to turn these cards face up. If an effect from cards outside of this set does turn one face up, the effect causing it to be a 2/2 Horror creature ends.")
        ruling("2022-06-10", "An effect may refer to a card, spell, or permanent that “has an Adventure.” This refers to a card, spell, or permanent that has an adventurer card’s set of alternative characteristics, even if they’re not being used and even if that card was never cast as an Adventure.")
        ruling("2022-06-10", "Casting a card as an Adventure isn’t casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2022-06-10", "If a creature enters the battlefield as a copy of a face-down creature or if a token is created that's a copy of one, that copy has the same characteristics as the face-down creature (in this case, a 2/2 Horror creature with no other characteristics), even though the copy is face up.")
        ruling("2022-06-10", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2022-06-10", "Once the permanents are face down, no player may mix them up on the battlefield or otherwise try to hide or disguise which card is which.")
    }
}
