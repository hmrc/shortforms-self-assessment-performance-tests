/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.shortforms.simulation

import io.gatling.core.scenario.Simulation
import uk.gov.hmrc.performance.simulation.PerformanceTestRunner
import uk.gov.hmrc.perftests.shortforms.request.AuthRequest._

class SA1Simulation extends Simulation with PerformanceTestRunner {

  setup("shortforms-sa1", "Shortforms SA1")
    .withRequests(
      getAuthPage,
      postAuthPage,
      getStartPage,
      clickStart,
      getFirstAndLastNamePage,
      postFirstAndLastNamePage("John", "Doe"),
      getAddPreviousLastNamePage,
      postAddPreviousLastNamePage("false"),
      getDateOfBirthPage,
      postDateOfBirthPage,
      getContactDetailsPage,
      postContactDetailsPage("user.test@digital.hmrc.co.uk", "+44123123123"),
      getAddressRedirect,
      getAddressLookupBegin,
      getAddressLookupCountryPicker,
      postAddressLookupCountryPicker("Ireland"),
      getManuallyEnterAddressPage,
      postManuallyEnterAddressPage(
        "25 Oakley Road",
        "Flat 69",
        "",
        "City of Test",
        "SW22 42F",
        "IE"
      ),
      getReviewAddress,
      getAddressDateMovedPage,
      postAddressDateMovedPage,
      getAddNinoPage,
      postAddNinoPage("false"),
      getNoNinoReasonPage,
      postNoNinoReasonPage("Reason"),
      getTaxReturnReasonsPage,
      postTaxReturnPage(),
      getOtherTaxReasonPage,
      postOtherTaxReasonDatePage("Reason"),
      getCheckAnswersPage,
      getChangeFirstLastName,
      postChangeFirstLastName("John Updated", "Last Updated"),
      getCheckAnswersPage,
      getChangeAddPreviousLastName,
      postChangeAddPreviousLastName("true"),
      getChangePreviousLastName,
      postChangePreviousLastName("Previous Last Name"),
      getCheckAnswersPage,
      getChangeDateOfBirth,
      postChangeDateOfBirth,
      getCheckAnswersPage,
      getChangeContactDetails,
      postChangeContactDetailsPage("updated.email@digital.hmrc.co.uk", "+44 2333 32222"),
      getCheckAnswersPage,
      getChangeAddNinoPage,
      postChangeAddNinoPage("true"),
      getChangeNationalInsturanceNumberPage,
      postChangeNationalInsturanceNumberPage("NM772208B"),
      getCheckAnswersPage,
      getChangeTaxReturnReasonsPage,
      postChangeTaxReturnReasonsPage(),
      getChangeDateUntaxedIncomeDirectorPage,
      postChangeDateUntaxedIncomeDirectorPage,
      getChangeDateLandPropertyPage,
      postChangeDateLandProperty,
      getChangeDateTaxableForeignIncomePage,
      postChangeDateTaxableForeignIncomePage,
      getChangeDateTrustSettlementPage,
      postChangeDateTrustSettlementPage,
      getChangeDateAnnualIncomePage,
      postChangeDateAnnualIncomePage,
      getChangeDateUntaxedIncomePayePage,
      postChangeDateUntaxedIncomePayePage,
      getChangeDateHighIncomeChildBenefitPage,
      postChangeDateHighIncomeChildBenefit,
      getChangeDateCapitalGainsTaxPage,
      postChangeDateCapitalGainsTaxPage,
      getCheckAnswersPage
    )

  runSimulation()
}
