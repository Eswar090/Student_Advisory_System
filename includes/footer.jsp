<%
String footerContextPath = request.getContextPath();
%>
<footer class="mt-16 bg-slate-950 text-slate-300 border-t border-slate-800">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 grid md:grid-cols-3 gap-8">
        <div>
            <div class="flex items-center gap-2 text-white text-xl font-semibold mb-4">
                <span class="grid place-items-center w-10 h-10 rounded-xl bg-gradient-to-br from-blue-600 to-indigo-600">
                    <svg class="w-5 h-5"><use href="<%= footerContextPath %>/assets/icons.svg#graduation-cap"></use></svg>
                </span>
                EduPulse
            </div>
            <p class="text-sm leading-7 text-slate-400">
                Transforming education through intelligent analytics, performance tracking, and personalized
                learning advisory.
            </p>
        </div>
        <div>
            <h3 class="text-white font-semibold mb-4">Quick Links</h3>
            <ul class="space-y-2 text-sm">
                <li><a href="<%= footerContextPath %>/index.jsp" class="hover:text-white">Home</a></li>
                <li><a href="<%= footerContextPath %>/index.jsp#about" class="hover:text-white">About</a></li>
                <li><a href="<%= footerContextPath %>/index.jsp#features" class="hover:text-white">Features</a></li>
                <li><a href="#contact" class="hover:text-white">Contact</a></li>
                <li><a href="#privacy" class="hover:text-white">Privacy Policy</a></li>
            </ul>
        </div>
        <div class="space-y-3 text-sm" id="contact">
            <h3 class="text-white font-semibold mb-4">Contact Information</h3>
            <p class="flex gap-2"><svg class="w-4 h-4 mt-0.5 text-blue-400"><use href="<%= footerContextPath %>/assets/icons.svg#mail"></use></svg> support@edupulse.com</p>
            <p class="flex gap-2"><svg class="w-4 h-4 mt-0.5 text-blue-400"><use href="<%= footerContextPath %>/assets/icons.svg#phone"></use></svg> +91 98765 43210</p>
            <p class="flex gap-2"><svg class="w-4 h-4 mt-0.5 text-blue-400"><use href="<%= footerContextPath %>/assets/icons.svg#map-pin"></use></svg> Venkatapur, Ghatkesar, Medchal-Malkajgiri district, Hyderabad, Telangana, India. 500 088</p>
            <div id="privacy" class="h-0"></div>
        </div>
    </div>
    <div class="border-t border-slate-800 py-4 text-center text-sm text-slate-500">
        Copyright 2026 EduPulse - Student Performance and Learning Advisory System.
    </div>
</footer>
<script src="<%= footerContextPath %>/js/app.js"></script>
</body>
</html>
