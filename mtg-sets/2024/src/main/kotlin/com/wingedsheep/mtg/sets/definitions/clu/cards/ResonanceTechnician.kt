package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ResonanceTechnician = card("Resonance Technician") {
    manaCost = "{3}{U/R}{U/R}"
    colorIdentity = "RU"
    typeLine = "Creature — Weird Detective"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature enters, you may discard a card. If you do, investigate twice.\n" +
        "{T}, Tap X untapped artifacts you control: Copy target instant or sorcery spell you control with mana value X. You may choose new targets for the copy."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.Investigate(2)))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.TapXPermanents(GameObjectFilter.Artifact))
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack.youControl().manaValueEqualsX())
        effect = Effects.CopyTargetSpell(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e7c9ff3-9db9-41c0-9c8b-067e694973c5.jpg?1783912571"
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
        ruling("2024-02-02", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "If a spell or ability has damage divided, the division can't be changed, although the targets receiving that damage still can. The same is true of spells and abilities that distribute counters.")
        ruling("2024-02-02", "If the spell that's copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2024-02-02", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "The copy is created on the stack, so it's not \"cast.\" Creating the copy won't cause abilities that trigger when a player casts a spell to trigger.")
        ruling("2024-02-02", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode. A different mode can't be chosen.")
    }
}
